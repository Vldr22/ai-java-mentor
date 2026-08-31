import { HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiParam, ApiPath } from '@config/api-paths';
import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';
import { ApiClient } from '@core/http/api-client';
import { QuestionPoolStatus } from '@interfaces/question-pool';

/**
 * Запросы к пулу вопросов. Только для админа.
 */
@Injectable({ providedIn: 'root' })
export class AdminQuestionApi {
  private readonly apiClient = inject(ApiClient);

  poolStatus(): Observable<QuestionPoolStatus[]> {
    return this.apiClient.get<QuestionPoolStatus[]>(ApiPath.ADMIN_POOL_STATUS);
  }

  /**
   * Удаляет пул темы целиком. Вопросы сгенерируются заново при первой же сессии.
   */
  deleteTopicQuestions(topicName: TopicName, contentType: ContentType): Observable<void> {
    return this.apiClient.deleteNoContent(ApiPath.adminTopicQuestions(topicName), {
      params: new HttpParams().set(ApiParam.CONTENT_TYPE, contentType),
    });
  }
}
