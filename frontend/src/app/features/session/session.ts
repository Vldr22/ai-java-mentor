import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { NavigationService } from '@core/services/navigation.service';
import {LearningMode, SessionLength} from '@core/models/models';
import { SessionStateService } from './session-state.service';
import {QuizComponent} from '@features/session/components/quiz/quiz.component';
import {FlashcardComponent} from '@features/session/components/flashcard/flashcard.component';
import {CodeReviewComponent} from '@features/session/components/code-review/code-review.component';
import {ConfirmDialogComponent} from '@shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'ajm-session',
  templateUrl: './session.html',
  styleUrl: './session.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QuizComponent, FlashcardComponent, CodeReviewComponent, ConfirmDialogComponent],
  providers: [SessionStateService]
})
export class SessionComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly nav = inject(NavigationService);

  protected readonly state = inject(SessionStateService);

  protected readonly showAbandonConfirm = signal(false);

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    const mode = (history.state?.mode as LearningMode) ?? 'QUIZ';
    const sessionLength = (history.state?.sessionLength as SessionLength) ?? 'MEDIUM';
    if (!id) {
      this.nav.goHome();
      return;
    }
    this.state.init(id, mode, sessionLength);
  }

  protected goHome(): void {
    this.nav.goHome();
  }

  protected requestAbandon(): void {
    if (this.state.answeredCount() === 0) {
      this.nav.goHome();
      return;
    }
    this.showAbandonConfirm.set(true);
  }

  protected confirmAbandon(): void {
    this.nav.goHome();
  }

  protected cancelAbandon(): void {
    this.showAbandonConfirm.set(false);
  }
}
