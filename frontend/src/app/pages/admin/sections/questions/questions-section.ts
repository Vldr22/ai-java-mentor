import { ChangeDetectionStrategy, Component, computed, inject, resource, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleChange, MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { firstValueFrom } from 'rxjs';
import { topicLabelOf } from '@config/topics';
import { ContentType, isContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';
import { AdminQuestionApi } from '@core/http/admin-question-api';
import { NavigationService } from '@core/services/navigation.service';
import { NotificationService } from '@core/services/notification.service';
import { QuestionPoolStatus } from '@interfaces/question-pool';
import {
  CONTENT_TYPE_LABELS,
  CONTENT_TYPE_OPTIONS,
  POOL_COLUMNS,
  QUESTIONS_LABELS,
} from '@pages/admin/sections/questions/questions-labels';
import { ConfirmDialog, ConfirmDialogData } from '@shared/ui/confirm-dialog/confirm-dialog';
import { toPercent } from '@shared/utils/percent.utils';

@Component({
  selector: 'ajm-questions-section',
  templateUrl: './questions-section.html',
  styleUrl: './questions-section.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    MatButtonModule,
    MatButtonToggleModule,
    MatDialogModule,
    MatProgressBarModule,
    MatTableModule,
  ],
})
export class QuestionsSection {
  private readonly adminQuestionApi = inject(AdminQuestionApi);
  private readonly navigationService = inject(NavigationService);
  private readonly notificationService = inject(NotificationService);
  private readonly dialog = inject(MatDialog);

  protected readonly labels = QUESTIONS_LABELS;
  protected readonly columns = POOL_COLUMNS;
  protected readonly contentTypes = CONTENT_TYPE_OPTIONS;
  protected readonly contentTypeLabels = CONTENT_TYPE_LABELS;

  /** Теория по умолчанию: пулы там больше и обращаются к ним чаще. */
  protected readonly selectedContentType = signal(ContentType.THEORY);

  private readonly poolResource = resource({
    loader: () => firstValueFrom(this.adminQuestionApi.poolStatus()),
    defaultValue: [] as QuestionPoolStatus[],
  });

  protected readonly isLoading = this.poolResource.isLoading;

  /**
   * Обзор приходит одним ответом по всем парам, поэтому переключение типа
   * не требует запроса - список отбирается на месте.
   */
  protected readonly pool = computed(() =>
    this.poolResource.value().filter((row) => row.contentType === this.selectedContentType()),
  );

  protected selectContentType(event: MatButtonToggleChange): void {
    if (isContentType(event.value)) {
      this.selectedContentType.set(event.value);
    }
  }

  protected topicLabel(topicName: TopicName): string {
    return topicLabelOf(topicName);
  }

  protected openTopic(row: QuestionPoolStatus): void {
    this.navigationService.goToTopicQuestions(row.topicName, row.contentType);
  }

  protected fullness(row: QuestionPoolStatus): number {
    return toPercent(row.count, row.limit);
  }

  /**
   * Очистка спрашивает подтверждение: вопросы удаляются безвозвратно,
   * а наполнение заново - платный вызов модели.
   */
  protected requestClear(row: QuestionPoolStatus): void {
    const data: ConfirmDialogData = {
      title: this.labels.CLEAR_TITLE,
      message: this.labels.CLEAR_MESSAGE,
      confirmLabel: this.labels.CLEAR_CONFIRM,
      cancelLabel: this.labels.CLEAR_CANCEL,
    };

    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .subscribe((confirmed) => {
        if (confirmed === true) {
          void this.clearTopic(row.topicName, row.contentType);
        }
      });
  }

  private async clearTopic(topicName: TopicName, contentType: ContentType): Promise<void> {
    try {
      await firstValueFrom(this.adminQuestionApi.deleteTopicQuestions(topicName, contentType));
      this.notificationService.success(this.labels.CLEARED);
      this.poolResource.reload();
    } catch {
      // об отказе сообщил перехватчик
    }
  }
}
