import { HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiParam, ApiPath, SortDirection } from '@config/api-paths';
import { ApiClient } from '@core/http/api-client';
import { AiUsage } from '@interfaces/ai-usage';
import { IsoDate } from '@interfaces/common-response';

/**
 * Запросы к расходу на AI. Только для админа.
 */
@Injectable({ providedIn: 'root' })
export class AdminUsageApi {
  private readonly apiClient = inject(ApiClient);

  today(): Observable<AiUsage> {
    return this.apiClient.get<AiUsage>(ApiPath.ADMIN_USAGE_TODAY);
  }

  /**
   * Дни идут от свежих к старым: в таблице сначала смотрят на последние.
   */
  range(startDate: IsoDate, endDate: IsoDate): Observable<AiUsage[]> {
    const params = new HttpParams()
      .set(ApiParam.START_DATE, startDate)
      .set(ApiParam.END_DATE, endDate)
      .set(ApiParam.DIRECTION, SortDirection.DESC);

    return this.apiClient.get<AiUsage[]>(ApiPath.ADMIN_USAGE, { params });
  }
}
