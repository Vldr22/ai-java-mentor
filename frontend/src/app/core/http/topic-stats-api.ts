import { HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiParam, ApiPath } from '@config/api-paths';
import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';
import { ApiClient } from '@core/http/api-client';
import { silentErrors } from '@core/http/http-context';
import { TopicStats } from '@interfaces/topic-stats';

/**
 * Запросы к статистике по темам.
 */
@Injectable({ providedIn: 'root' })
export class TopicStatsApi {
  private readonly apiClient = inject(ApiClient);

  findAll(contentType: ContentType): Observable<TopicStats[]> {
    return this.apiClient.get<TopicStats[]>(ApiPath.TOPIC_STATS, {
      params: this.toParams(contentType),
    });
  }

  /**
   * Статистика по одной теме. Её отсутствие - обычное дело для непройденной темы,
   * поэтому ошибки не показываются пользователю: вызывающий сам решает, что показать.
   */
  findByTopic(topicName: TopicName, contentType: ContentType): Observable<TopicStats> {
    return this.apiClient.get<TopicStats>(ApiPath.topicStats(topicName), {
      params: this.toParams(contentType),
      context: silentErrors(),
    });
  }

  private toParams(contentType: ContentType): HttpParams {
    return new HttpParams().set(ApiParam.CONTENT_TYPE, contentType);
  }
}
