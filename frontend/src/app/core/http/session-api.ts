import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiPath } from '@config/api-paths';
import { LearningMode } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';
import { TopicName } from '@enums/topic-name';
import { ApiClient } from '@core/http/api-client';
import { Session } from '@interfaces/session';

/**
 * Запросы к сессиям обучения.
 */
@Injectable({ providedIn: 'root' })
export class SessionApi {
  private readonly apiClient = inject(ApiClient);

  create(topicName: TopicName, mode: LearningMode, sessionLength: SessionLength): Observable<Session> {
    return this.apiClient.post<Session>(ApiPath.SESSIONS, { topicName, mode, sessionLength });
  }
}
