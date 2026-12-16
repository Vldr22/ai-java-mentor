import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiPath } from '@config/api-paths';
import { LearningMode } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';
import { TopicName } from '@enums/topic-name';
import { ApiClient } from '@core/http/api-client';
import { SseClient } from '@core/sse/sse-client';
import { SseCallbacks, SseStream } from '@core/sse/sse-stream';
import { AnswerRequest, AnswerResponse } from '@interfaces/answer';
import { Question } from '@interfaces/question';
import { Session, SessionResult } from '@interfaces/session';

/**
 * Запросы к сессиям обучения.
 */
@Injectable({ providedIn: 'root' })
export class SessionApi {
  private readonly apiClient = inject(ApiClient);
  private readonly sseClient = inject(SseClient);

  create(
    topicName: TopicName,
    mode: LearningMode,
    sessionLength: SessionLength,
  ): Observable<Session> {
    return this.apiClient.post<Session>(ApiPath.SESSIONS, { topicName, mode, sessionLength });
  }

  /**
   * Состояние сессии с сервера - источник истины при восстановлении страницы.
   * Чистое чтение: в отличие от prepare не запускает генерацию вопросов.
   */
  get(sessionId: string): Observable<Session> {
    return this.apiClient.get<Session>(ApiPath.session(sessionId));
  }

  /**
   * Готовит вопросы сессии. Может выполняться долго - вопросы иногда генерируются на лету.
   */
  prepare(sessionId: string): Observable<Session> {
    return this.apiClient.post<Session>(ApiPath.prepareSession(sessionId));
  }

  nextQuestion(sessionId: string): Observable<Question> {
    return this.apiClient.get<Question>(ApiPath.nextQuestion(sessionId));
  }

  /**
   * Ответ без обращения к модели - режим карточек с самооценкой.
   */
  submitAnswer(sessionId: string, request: AnswerRequest): Observable<AnswerResponse> {
    return this.apiClient.post<AnswerResponse>(ApiPath.answers(sessionId), request);
  }

  /**
   * Ответ с оценкой от модели: она приходит потоком по мере генерации.
   * В отличие от остальных методов возвращает не Observable, а поток с колбэками:
   * у него три взаимоисключающих финала, и объединять их в один тип значило бы
   * заставить вызывающий код разбирать события ветвлением.
   */
  streamAnswer(sessionId: string, request: AnswerRequest, callbacks: SseCallbacks): SseStream {
    return this.sseClient.stream(ApiPath.answersStream(sessionId), request, callbacks);
  }

  finish(sessionId: string): Observable<SessionResult> {
    return this.apiClient.post<SessionResult>(ApiPath.finishSession(sessionId));
  }
}
