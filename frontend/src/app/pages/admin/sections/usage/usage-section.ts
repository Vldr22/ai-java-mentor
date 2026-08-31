import { ChangeDetectionStrategy, Component, computed, inject, resource, signal } from '@angular/core';
import { MatButtonToggleChange, MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatTableModule } from '@angular/material/table';
import { firstValueFrom } from 'rxjs';
import { AdminUsageApi } from '@core/http/admin-usage-api';
import { AiUsage } from '@interfaces/ai-usage';
import { USAGE_COLUMNS, USAGE_LABELS } from '@pages/admin/sections/usage/usage-labels';
import {
  DEFAULT_USAGE_PERIOD,
  USAGE_PERIODS,
  USAGE_PERIOD_LABELS,
  UsagePeriod,
  isUsagePeriod,
  toDateRange,
} from '@pages/admin/sections/usage/usage-period';
import { toContinuousSeries } from '@pages/admin/sections/usage/usage-series';
import { formatCents, formatIsoDate, formatTokens } from '@shared/utils/format.utils';

/**
 * Итоги за период: считаются на фронте, отдельного эндпоинта под них нет.
 */
interface UsageTotals {
  requestCount: number;
  costCents: number;
}

@Component({
  selector: 'ajm-usage-section',
  templateUrl: './usage-section.html',
  styleUrl: './usage-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonToggleModule, MatTableModule],
})
export class UsageSection {
  private readonly adminUsageApi = inject(AdminUsageApi);

  protected readonly labels = USAGE_LABELS;
  protected readonly periods = USAGE_PERIODS;
  protected readonly columns = USAGE_COLUMNS;

  protected readonly periodLabels = USAGE_PERIOD_LABELS;
  protected readonly selectedPeriod = signal<UsagePeriod>(DEFAULT_USAGE_PERIOD);

  private readonly todayUsage = resource<AiUsage | null, unknown>({
    loader: () => firstValueFrom(this.adminUsageApi.today()),
    defaultValue: null,
  });

  /**
   * Период перезапрашивается сам при смене выбора.
   */
  private readonly rangeUsage = resource({
    params: () => ({ period: this.selectedPeriod() }),
    loader: ({ params }) => this.loadRange(params.period),
    defaultValue: [] as AiUsage[],
  });

  protected readonly today = this.todayUsage.value;
  protected readonly days = this.rangeUsage.value;
  protected readonly isLoading = this.rangeUsage.isLoading;

  /** Ряд теперь всегда полной длины, поэтому пустоту определяем по расходу, а не по числу строк. */
  protected readonly hasUsage = computed(() => this.days().some((day) => day.requestCount > 0));

  protected readonly totals = computed<UsageTotals>(() =>
    this.days().reduce(
      (sum, day) => ({
        requestCount: sum.requestCount + day.requestCount,
        costCents: sum.costCents + day.costCents,
      }),
      { requestCount: 0, costCents: 0 },
    ),
  );

  protected readonly formatCents = formatCents;
  protected readonly formatTokens = formatTokens;
  protected readonly formatIsoDate = formatIsoDate;

  protected selectPeriod(event: MatButtonToggleChange): void {
    if (isUsagePeriod(event.value)) {
      this.selectedPeriod.set(event.value);
    }
  }

  private async loadRange(period: UsagePeriod): Promise<AiUsage[]> {
    const range = toDateRange(period);
    const usage = await firstValueFrom(
      this.adminUsageApi.range(range.startDate, range.endDate),
    );

    return toContinuousSeries(usage, range.days);
  }
}
