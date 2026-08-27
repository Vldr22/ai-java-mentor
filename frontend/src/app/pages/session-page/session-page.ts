import {
  ChangeDetectionStrategy,
  Component,
  OnDestroy,
  OnInit,
  computed,
  inject,
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouteParam } from '@config/routes';
import { AppIcon } from '@constants/icons';
import { ContentType } from '@enums/content-type';
import { LearningMode, isLearningMode } from '@enums/learning-mode';
import { isSessionLength } from '@enums/session-length';
import { NavigationService } from '@core/services/navigation.service';
import { CodeReview } from '@pages/session-page/components/code-review/code-review';
import { Flashcard } from '@pages/session-page/components/flashcard/flashcard';
import { Quiz } from '@pages/session-page/components/quiz/quiz';
import { LEAVE_MESSAGES, SESSION_LABELS } from '@pages/session-page/session-labels';
import { SessionStore, SessionView } from '@pages/session-page/session-store';
import { ConfirmDialog, ConfirmDialogData } from '@shared/ui/confirm-dialog/confirm-dialog';

/** Размер крутящегося индикатора на экранах ожидания. */
const SPINNER_DIAMETER = 40;

/**
 * Подписи экранов ожидания. Разметка у них одинаковая, отличается только текст.
 */
const STATUS_LABELS: Partial<Record<SessionView, string>> = {
  [SessionView.PREPARING]: SESSION_LABELS.PREPARING,
  [SessionView.LOADING_QUESTION]: SESSION_LABELS.LOADING_QUESTION,
  [SessionView.FINISHING]: SESSION_LABELS.FINISHING,
};

@Component({
  selector: 'ajm-session-page',
  templateUrl: './session-page.html',
  styleUrl: './session-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [SessionStore],
  imports: [
    MatButtonModule,
    MatDialogModule,
    MatIconModule,
    MatProgressBarModule,
    MatProgressSpinnerModule,
    CodeReview,
    Flashcard,
    Quiz,
  ],
})
export class SessionPage implements OnInit, OnDestroy {
  private readonly route = inject(ActivatedRoute);
  private readonly navigationService = inject(NavigationService);
  private readonly dialog = inject(MatDialog);

  protected readonly store = inject(SessionStore);

  protected readonly labels = SESSION_LABELS;
  protected readonly icons = AppIcon;
  protected readonly spinnerDiameter = SPINNER_DIAMETER;
  protected readonly sessionView = SessionView;
  protected readonly learningMode = LearningMode;

  /** Подпись текущего экрана ожидания; на остальных экранах пуста. */
  protected readonly statusLabel = computed(() => STATUS_LABELS[this.store.view()] ?? '');

  /** Вопрос показывается отдельной карточкой, только если это текст, а не фрагмент кода. */
  protected readonly hasQuestionCard = computed(
    () => this.store.contentType() === ContentType.THEORY,
  );

  /**
   * Режим и длина приходят состоянием перехода и теряются при перезагрузке страницы,
   * поэтому проверяются, а не приводятся к типу на веру.
   */
  ngOnInit(): void {
    const sessionId = this.route.snapshot.paramMap.get(RouteParam.SESSION_ID);
    const mode = history.state?.mode;
    const sessionLength = history.state?.sessionLength;

    if (sessionId === null || !isLearningMode(mode) || !isSessionLength(sessionLength)) {
      this.navigationService.goHome();
      return;
    }

    this.store.init({ sessionId, mode, sessionLength });
  }

  ngOnDestroy(): void {
    this.store.destroy();
  }

  /**
   * Выход без ответов не требует подтверждения: терять нечего.
   * Без режима сессия ещё не начиналась - тот же случай.
   */
  protected requestLeave(): void {
    const mode = this.store.mode();

    if (mode === null || !this.store.hasAnswers()) {
      this.store.leave();
      return;
    }

    const data: ConfirmDialogData = {
      title: this.labels.LEAVE_TITLE,
      message: LEAVE_MESSAGES[mode],
      confirmLabel: this.labels.LEAVE_CONFIRM,
      cancelLabel: this.labels.LEAVE_CANCEL,
    };

    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .subscribe((confirmed) => {
        if (confirmed === true) {
          this.store.leave();
        }
      });
  }

  protected goHome(): void {
    this.navigationService.goHome();
  }
}
