import { ChangeDetectionStrategy, Component, computed, inject, resource, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatTableModule } from '@angular/material/table';
import { debounceTime, firstValueFrom } from 'rxjs';
import { ApiParam, SortDirection, SortDirectionValue } from '@config/api-paths';
import { RouteParam } from '@config/routes';
import { topicLabelOf } from '@config/topics';
import { AppIcon } from '@constants/icons';
import { ContentType, isContentType } from '@enums/content-type';
import { QuestionSortBy } from '@enums/question-sort-by';
import { TopicName, isTopicName } from '@enums/topic-name';
import { AdminQuestionApi } from '@core/http/admin-question-api';
import { NavigationService } from '@core/services/navigation.service';
import { NotificationService } from '@core/services/notification.service';
import { PagedResponse } from '@interfaces/paged-response';
import { PoolQuestion } from '@interfaces/question-pool';
import { CONTENT_TYPE_LABELS } from '@pages/admin/sections/questions/questions-labels';
import { providePaginatorLabels } from '@pages/admin/sections/questions/topic-questions/paginator-labels';
import {
  QuestionDialog,
  QuestionDialogData,
} from '@pages/admin/sections/questions/topic-questions/question-dialog/question-dialog';
import {
  DEFAULT_PAGE_SIZE,
  DEFAULT_SORT_COLUMN,
  PAGE_SIZE_OPTIONS,
  QUESTION_COLUMNS,
  QUESTION_DIALOG_MAX_WIDTH,
  QUESTION_DIALOG_WIDTH,
  SEARCH_DEBOUNCE_MS,
  SORTABLE_COLUMNS,
  TOPIC_QUESTIONS_LABELS,
} from '@pages/admin/sections/questions/topic-questions/topic-questions-labels';
import { ConfirmDialog, ConfirmDialogData } from '@shared/ui/confirm-dialog/confirm-dialog';
import { formatIsoDateTime } from '@shared/utils/format.utils';
import { getScoreClass } from '@shared/utils/score.utils';

@Component({
  selector: 'ajm-topic-questions',
  templateUrl: './topic-questions.html',
  styleUrl: './topic-questions.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [providePaginatorLabels()],
  imports: [
    ReactiveFormsModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatSortModule,
    MatTableModule,
  ],
})
export class TopicQuestions {
  private readonly route = inject(ActivatedRoute);
  private readonly adminQuestionApi = inject(AdminQuestionApi);
  private readonly navigationService = inject(NavigationService);
  private readonly notificationService = inject(NotificationService);
  private readonly dialog = inject(MatDialog);

  protected readonly labels = TOPIC_QUESTIONS_LABELS;
  protected readonly columns = QUESTION_COLUMNS;
  protected readonly icons = AppIcon;
  protected readonly pageSizeOptions = PAGE_SIZE_OPTIONS;
  protected readonly defaultSortColumn = DEFAULT_SORT_COLUMN;
  protected readonly formatIsoDateTime = formatIsoDateTime;

  protected readonly search = new FormControl('', { nonNullable: true });

  /**
   * Ввод придерживается: печатают быстрее, чем отвечает сервер,
   * и запрос на каждую букву только грузил бы его.
   */
  private readonly searchValue = toSignal(
    this.search.valueChanges.pipe(debounceTime(SEARCH_DEBOUNCE_MS)),
    { initialValue: '' },
  );

  private readonly sortBy = signal(QuestionSortBy.CREATED_AT);
  private readonly direction = signal<SortDirectionValue>(SortDirection.DESC);
  private readonly page = signal(0);
  private readonly size = signal(DEFAULT_PAGE_SIZE);

  /** Пара «тема и тип контента» приходит из адреса, поэтому проверяется, а не принимается на веру. */
  private readonly target = computed(() => this.readTarget());

  private readonly questionsResource = resource({
    params: () => ({
      target: this.target(),
      search: this.searchValue().trim(),
      sortBy: this.sortBy(),
      direction: this.direction(),
      page: this.page(),
      size: this.size(),
    }),
    loader: ({ params }) => this.loadQuestions(params),
    defaultValue: null,
  });

  protected readonly isLoading = this.questionsResource.isLoading;
  protected readonly questions = computed(() => this.questionsResource.value()?.content ?? []);
  protected readonly totalElements = computed(
    () => this.questionsResource.value()?.totalElements ?? 0,
  );

  protected readonly pageIndex = this.page.asReadonly();
  protected readonly pageSize = this.size.asReadonly();

  protected readonly title = computed(() => {
    const target = this.target();

    return target === null
      ? ''
      : `${topicLabelOf(target.topicName)} — ${CONTENT_TYPE_LABELS[target.contentType]}`;
  });

  /**
   * Смена условий отбора возвращает на первую страницу: на седьмой странице
   * нового результата может не быть вовсе.
   */
  protected changeSort(sort: Sort): void {
    const sortBy = SORTABLE_COLUMNS[sort.active];

    if (sortBy === undefined) {
      return;
    }

    this.sortBy.set(sortBy);
    this.direction.set(sort.direction === 'asc' ? SortDirection.ASC : SortDirection.DESC);
    this.page.set(0);
  }

  protected changePage(event: PageEvent): void {
    this.page.set(event.pageIndex);
    this.size.set(event.pageSize);
  }

  protected goToOverview(): void {
    this.navigationService.goToAdminQuestions();
  }

  /**
   * Невыданный вопрос показывает прочерк вместо нуля: балла у него нет,
   * а крашеный красным ноль читался бы как плохая оценка.
   */
  protected bestScoreLabel(question: PoolQuestion): string {
    return question.usedCount === 0 ? this.labels.NO_SCORE : `${question.bestScore}`;
  }

  protected bestScoreClass(question: PoolQuestion): string {
    return question.usedCount === 0 ? '' : getScoreClass(question.bestScore);
  }

  /**
   * В таблице содержимое обрезано - целиком вопрос показывается диалогом.
   * Для код-ревью это единственный способ увидеть код размеченным.
   */
  protected openQuestion(question: PoolQuestion): void {
    const data: QuestionDialogData = {
      title: this.title(),
      content: question.content,
    };

    this.dialog.open(QuestionDialog, {
      data,
      width: QUESTION_DIALOG_WIDTH,
      maxWidth: QUESTION_DIALOG_MAX_WIDTH,
    });
  }

  protected requestDelete(question: PoolQuestion): void {
    const data: ConfirmDialogData = {
      title: this.labels.DELETE_TITLE,
      message: this.labels.DELETE_MESSAGE,
      confirmLabel: this.labels.DELETE_CONFIRM,
      cancelLabel: this.labels.DELETE_CANCEL,
    };

    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .subscribe((confirmed) => {
        if (confirmed === true) {
          void this.deleteQuestion(question.id);
        }
      });
  }

  private async deleteQuestion(id: string): Promise<void> {
    try {
      await firstValueFrom(this.adminQuestionApi.deleteQuestion(id));
      this.notificationService.success(this.labels.DELETED);
      this.questionsResource.reload();
    } catch {
      // об отказе сообщил перехватчик
    }
  }

  private readTarget(): { topicName: TopicName; contentType: ContentType } | null {
    const topicName = this.route.snapshot.paramMap.get(RouteParam.TOPIC_NAME);
    const contentType = this.route.snapshot.queryParamMap.get(ApiParam.CONTENT_TYPE);

    if (!isTopicName(topicName) || !isContentType(contentType)) {
      return null;
    }

    return { topicName, contentType };
  }

  private async loadQuestions(params: {
    target: { topicName: TopicName; contentType: ContentType } | null;
    search: string;
    sortBy: QuestionSortBy;
    direction: SortDirectionValue;
    page: number;
    size: number;
  }): Promise<PagedResponse<PoolQuestion> | null> {
    if (params.target === null) {
      this.navigationService.goToAdminQuestions();
      return null;
    }

    return firstValueFrom(
      this.adminQuestionApi.findQuestions({
        topicName: params.target.topicName,
        contentType: params.target.contentType,
        search: params.search,
        sortBy: params.sortBy,
        direction: params.direction,
        page: params.page,
        size: params.size,
      }),
    );
  }
}
