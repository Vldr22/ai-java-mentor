import { HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiParam, ApiPath, SortDirectionValue } from '@config/api-paths';
import { ContentType } from '@enums/content-type';
import { QuestionSortBy } from '@enums/question-sort-by';
import { TopicName } from '@enums/topic-name';
import { ApiClient } from '@core/http/api-client';
import { PagedResponse } from '@interfaces/paged-response';
import { PoolQuestion, QuestionPoolStatus } from '@interfaces/question-pool';

/**
 * Что нужно для запроса страницы пула. Параметров много и они одной природы,
 * поэтому едут одной записью, а не списком аргументов.
 */
export interface QuestionPoolQuery {
  topicName: TopicName;
  contentType: ContentType;
  search: string;
  sortBy: QuestionSortBy;
  direction: SortDirectionValue;
  page: number;
  size: number;
}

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
   * Постраничный список вопросов темы. Поиск идёт по содержимому и не обязателен.
   */
  findQuestions(query: QuestionPoolQuery): Observable<PagedResponse<PoolQuestion>> {
    let params = new HttpParams()
      .set(ApiParam.CONTENT_TYPE, query.contentType)
      .set(ApiParam.SORT_BY, query.sortBy)
      .set(ApiParam.DIRECTION, query.direction)
      .set(ApiParam.PAGE, query.page)
      .set(ApiParam.SIZE, query.size);

    if (query.search.length > 0) {
      params = params.set(ApiParam.SEARCH, query.search);
    }

    return this.apiClient.get<PagedResponse<PoolQuestion>>(
      ApiPath.adminTopicQuestions(query.topicName),
      { params },
    );
  }

  deleteQuestion(id: string): Observable<void> {
    return this.apiClient.deleteNoContent(ApiPath.adminQuestion(id));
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
