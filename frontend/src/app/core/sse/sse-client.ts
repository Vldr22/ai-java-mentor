import { Injectable } from '@angular/core';
import { createParser, type EventSourceMessage } from 'eventsource-parser';
import { DEFAULT_ERROR_MESSAGE, HTTP_ERROR_MESSAGES, NO_CONNECTION_STATUS } from '@constants/error-messages';
import { ContentTypeHeader, HttpHeader } from '@constants/http-headers';
import { SseEventName } from '@constants/sse-events';
import { SseCallbacks, SseStream } from '@core/sse/sse-stream';
import { CommonResponse } from '@interfaces/common-response';
import { environment } from '@env/environment';

/** Имя ошибки, которой fetch сообщает об отмене запроса. */
const ABORT_ERROR_NAME = 'AbortError';

interface CompletePayload {
  sessionCompleted: boolean;
}

interface ErrorPayload {
  message?: string;
}

/**
 * Клиент серверных событий поверх fetch.
 *
 * Штатный EventSource не подходит: он умеет только GET, а отправка ответа - это POST с телом.
 * Переподключение намеренно не реализовано: повторный запрос сохранил бы ответ дважды
 * и оплатил бы ещё один вызов модели.
 */
@Injectable({ providedIn: 'root' })
export class SseClient {
  private readonly baseUrl = environment.apiUrl;

  stream(path: string, body: unknown, callbacks: SseCallbacks): SseStream {
    const controller = new AbortController();
    void this.run(path, body, callbacks, controller.signal);

    return { close: () => controller.abort() };
  }

  private async run(path: string, body: unknown, callbacks: SseCallbacks, signal: AbortSignal): Promise<void> {
    try {
      const response = await fetch(`${this.baseUrl}${path}`, {
        method: 'POST',
        headers: {
          [HttpHeader.CONTENT_TYPE]: ContentTypeHeader.JSON,
          [HttpHeader.ACCEPT]: ContentTypeHeader.EVENT_STREAM
        },
        body: JSON.stringify(body),
        credentials: 'same-origin',
        signal
      });

      if (!response.ok) {
        callbacks.onError(await this.toErrorMessage(response));
        return;
      }

      if (!this.isEventStream(response) || response.body === null) {
        callbacks.onError(DEFAULT_ERROR_MESSAGE);
        return;
      }

      await this.read(response.body, callbacks);
    } catch (error) {
      if (this.isAborted(error)) {
        return;
      }

      callbacks.onError(HTTP_ERROR_MESSAGES[NO_CONNECTION_STATUS]);
    }
  }

  private async read(body: ReadableStream<Uint8Array>, callbacks: SseCallbacks): Promise<void> {
    let finished = false;

    const parser = createParser({
      onEvent: (event: EventSourceMessage) => {
        finished = this.handleEvent(event, callbacks) || finished;
      }
    });

    const reader = body.getReader();
    const decoder = new TextDecoder();

    while (true) {
      const { done, value } = await reader.read();

      if (done) {
        break;
      }

      parser.feed(decoder.decode(value, { stream: true }));
    }

    if (!finished) {
      callbacks.onInterrupted();
    }
  }

  /**
   * Возвращает признак того, что поток завершился - штатно или ошибкой.
   */
  private handleEvent(event: EventSourceMessage, callbacks: SseCallbacks): boolean {
    if (event.event === SseEventName.COMPLETE) {
      callbacks.onComplete(this.parsePayload<CompletePayload>(event.data)?.sessionCompleted ?? false);
      return true;
    }

    if (event.event === SseEventName.ERROR) {
      callbacks.onError(this.parsePayload<ErrorPayload>(event.data)?.message ?? DEFAULT_ERROR_MESSAGE);
      return true;
    }

    callbacks.onChunk(event.data);
    return false;
  }

  /**
   * Сообщение об отказе берётся из тела ответа - там тот же формат, что у обычных запросов.
   */
  private async toErrorMessage(response: Response): Promise<string> {
    try {
      const body = await response.json() as CommonResponse<unknown>;
      const detail = body.problemDetail?.detail;

      if (detail !== undefined) {
        return detail;
      }
    } catch {
      // тело отсутствует или не в ожидаемом формате - берём сообщение по статусу
    }

    return HTTP_ERROR_MESSAGES[response.status] ?? DEFAULT_ERROR_MESSAGE;
  }

  private parsePayload<T>(data: string): T | null {
    try {
      return JSON.parse(data) as T;
    } catch {
      return null;
    }
  }

  private isEventStream(response: Response): boolean {
    return response.headers.get(HttpHeader.CONTENT_TYPE)?.includes(ContentTypeHeader.EVENT_STREAM) ?? false;
  }

  private isAborted(error: unknown): boolean {
    return error instanceof DOMException && error.name === ABORT_ERROR_NAME;
  }
}
