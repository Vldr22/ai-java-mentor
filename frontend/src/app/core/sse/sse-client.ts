import {Injectable} from '@angular/core';
import {createParser, type EventSourceMessage} from 'eventsource-parser';
import {
  DEFAULT_ERROR_MESSAGE,
  HTTP_ERROR_MESSAGES,
  NO_CONNECTION_STATUS,
} from '@constants/error-messages';
import {ContentTypeHeader, HttpHeader, HttpMethod} from '@constants/http-headers';
import {SseEventName} from '@constants/sse-events';
import {toApiUrl} from '@core/api-url';
import {SseCallbacks, SseStream} from '@core/sse/sse-stream';
import {CommonResponse} from '@interfaces/common-response';
import {parseJsonOr} from '@shared/utils/json.utils';

/** Имя ошибки, которой fetch сообщает об отмене запроса. */
const ABORT_ERROR_NAME = 'AbortError';

/** Кусок оценки едет в обёртке - иначе разбор событий съел бы ведущий пробел. */
interface ChunkPayload {
  text?: string;
}

interface CompletePayload {
  sessionCompleted: boolean;
}

/** Если завершающее событие не удалось разобрать, считаем сессию незавершённой. */
const COMPLETE_FALLBACK: CompletePayload = {sessionCompleted: false};

/** Ошибка внутри потока приходит в том же виде, что и отказ обычного запроса. */
type ErrorPayload = Partial<CommonResponse<unknown>>;

const ERROR_FALLBACK: ErrorPayload = {};

/**
 * Клиент серверных событий поверх fetch.
 *
 * Штатный EventSource не подходит: он умеет только GET, а отправка ответа - это POST с телом.
 * Переподключение намеренно не реализовано: повторный запрос сохранил бы ответ дважды
 * и оплатил бы ещё один вызов модели.
 */
@Injectable({providedIn: 'root'})
export class SseClient {
  stream(path: string, body: unknown, callbacks: SseCallbacks): SseStream {
    const controller = new AbortController();
    void this.run(path, body, callbacks, controller.signal);

    return {close: () => controller.abort()};
  }

  private async run(
    path: string,
    body: unknown,
    callbacks: SseCallbacks,
    signal: AbortSignal,
  ): Promise<void> {
    try {
      const stream = await this.open(path, body, callbacks, signal);

      if (stream !== null) {
        await this.read(stream, callbacks);
      }
    } catch (error) {
      if (this.isAborted(error)) {
        return;
      }

      callbacks.onError(HTTP_ERROR_MESSAGES[NO_CONNECTION_STATUS]);
    }
  }

  /**
   * Открывает поток. Null означает, что сервер ответил отказом
   * и вызывающая сторона уже оповещена.
   */
  private async open(
    path: string,
    body: unknown,
    callbacks: SseCallbacks,
    signal: AbortSignal,
  ): Promise<ReadableStream<Uint8Array> | null> {
    const response = await fetch(toApiUrl(path), {
      method: HttpMethod.POST,
      headers: {
        [HttpHeader.CONTENT_TYPE]: ContentTypeHeader.JSON,
        [HttpHeader.ACCEPT]: ContentTypeHeader.EVENT_STREAM,
      },
      body: JSON.stringify(body),
      credentials: 'same-origin',
      signal,
    });

    if (!response.ok) {
      callbacks.onError(await this.toErrorMessage(response));
      return null;
    }

    if (!this.isEventStream(response) || response.body === null) {
      callbacks.onError(DEFAULT_ERROR_MESSAGE);
      return null;
    }

    return response.body;
  }

  /**
   * Читает поток до конца. Если завершающее событие так и не пришло,
   * соединение оборвалось на середине генерации.
   */
  private async read(body: ReadableStream<Uint8Array>, callbacks: SseCallbacks): Promise<void> {
    let completed = false;

    const parser = createParser({
      onEvent: (event: EventSourceMessage) => {
        if (this.handleEvent(event, callbacks)) {
          completed = true;
        }
      },
    });

    const reader = body.getReader();
    const decoder = new TextDecoder();

    while (true) {
      const {done, value} = await reader.read();

      if (done) {
        break;
      }

      parser.feed(decoder.decode(value, {stream: true}));
    }

    if (!completed) {
      callbacks.onInterrupted();
    }
  }

  /**
   * Возвращает признак того, что поток завершился - штатно или ошибкой.
   */
  private handleEvent(event: EventSourceMessage, callbacks: SseCallbacks): boolean {
    switch (event.event) {
      case SseEventName.COMPLETE: {
        const payload = parseJsonOr<CompletePayload>(event.data, COMPLETE_FALLBACK);
        callbacks.onComplete(payload.sessionCompleted);

        return true;
      }

      case SseEventName.ERROR: {
        const payload = parseJsonOr<ErrorPayload>(event.data, ERROR_FALLBACK);
        callbacks.onError(this.toDetail(payload, DEFAULT_ERROR_MESSAGE));

        return true;
      }

      default:
        callbacks.onChunk(this.toChunkText(event.data));

        return false;
    }
  }

  /**
   * Сообщение об отказе берётся из тела ответа - там тот же формат, что у обычных запросов.
   */
  private async toErrorMessage(response: Response): Promise<string> {
    const byStatus = HTTP_ERROR_MESSAGES[response.status] ?? DEFAULT_ERROR_MESSAGE;

    try {
      return this.toDetail((await response.json()) as ErrorPayload, byStatus);
    } catch {
      return byStatus;
    }
  }

  /**
   * Описание ошибки одинаково для отказа до начала потока и для ошибки внутри него -
   * бэкенд шлёт в обоих случаях общую обёртку ответа.
   */
  private toDetail(payload: ErrorPayload, fallback: string): string {
    return payload.problemDetail?.detail ?? fallback;
  }

  /**
   * Запасной вариант - принять кусок как есть. Он нужен только против бэкенда прошлой версии:
   * во время выката новый интерфейс какое-то время работает со старым сервером.
   */
  private toChunkText(data: string): string {
    return parseJsonOr<ChunkPayload>(data, {text: data}).text ?? '';
  }

  private isEventStream(response: Response): boolean {
    const contentType = response.headers.get(HttpHeader.CONTENT_TYPE);

    return contentType?.includes(ContentTypeHeader.EVENT_STREAM) ?? false;
  }

  private isAborted(error: unknown): boolean {
    return error instanceof DOMException && error.name === ABORT_ERROR_NAME;
  }
}
