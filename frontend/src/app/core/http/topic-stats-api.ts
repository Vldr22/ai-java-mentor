import { HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiParam, ApiPath } from '@config/api-paths';
import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';
import { ApiClient } from '@core/http/api-client';
import { TopicStats } from '@interfaces/topic-stats';

/**
 * Запросы к статистике по темам.
 */
@Injectable({ providedIn: 'root' })
export class TopicStatsApi {
  private readonly apiClient = inject(ApiClient);

  findAll(contentType: ContentType): Observable<TopicStats[]> {
    const params = new HttpParams().set(ApiParam.CONTENT_TYPE, contentType);

    return this.apiClient.get<TopicStats[]>(ApiPath.TOPIC_STATS, params);
  }

  findByTopic(topicName: TopicName, contentType: ContentType): Observable<TopicStats> {
    const params = new HttpParams().set(ApiParam.CONTENT_TYPE, contentType);

    return this.apiClient.get<TopicStats>(ApiPath.topicStats(topicName), params);
  }
}
