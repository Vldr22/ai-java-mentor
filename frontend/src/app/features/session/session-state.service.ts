import { inject, Injectable, signal, DestroyRef, computed } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ApiService } from '@core/services/api.service';
import { NavigationService } from '@core/services/navigation.service';
import { Question, AnswerResponse, SelfEvaluation, LearningMode, SessionLength } from '@core/models/models';

@Injectable()
export class SessionStateService {
  private readonly api = inject(ApiService);
  private readonly nav = inject(NavigationService);
  private readonly destroyRef = inject(DestroyRef);

  // ===== State =====
  readonly sessionId = signal<string>('');
  readonly sessionMode = signal<LearningMode>('QUIZ');
  readonly sessionLength = signal<SessionLength>('MEDIUM');
  readonly questionNumber = signal(0);

  readonly question = signal<Question | null>(null);
  readonly answer = signal<AnswerResponse | null>(null);

  readonly isLoading = signal(false);
  readonly isSubmitting = signal(false);
  readonly isFinishing = signal(false);

  // ===== Computed =====
  readonly maxQuestions = computed(() => {
    const map: Record<SessionLength, number> = { SHORT: 5, MEDIUM: 10, LONG: 20 };
    return map[this.sessionLength()];
  });

  // ===== Actions =====
  init(sessionId: string, mode: LearningMode, sessionLength: SessionLength): void {
    this.sessionId.set(sessionId);
    this.sessionMode.set(mode);
    this.sessionLength.set(sessionLength);
    this.loadNextQuestion();
  }

  loadNextQuestion(): void {
    this.isLoading.set(true);
    this.answer.set(null);
    this.questionNumber.update(n => n + 1);

    this.api.getNextQuestion(this.sessionId())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: question => {
          this.question.set(question);
          this.isLoading.set(false);
        },
        error: () => this.isLoading.set(false)
      });
  }

  submitAnswer(userAnswer: string): void {
    if (!this.question() || !userAnswer.trim()) return;

    this.isSubmitting.set(true);

    this.api.submitAnswer(this.sessionId(), {
      questionId: this.question()!.questionId,
      userAnswer
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: answer => {
          this.answer.set(answer);
          this.isSubmitting.set(false);
          if (answer.sessionCompleted) {
            this.finishSession();
          }
        },
        error: () => this.isSubmitting.set(false)
      });
  }

  submitSelfEvaluation(evaluation: SelfEvaluation): void {
    if (!this.question()) return;

    this.isSubmitting.set(true);

    this.api.submitAnswer(this.sessionId(), {
      questionId: this.question()!.questionId,
      selfEvaluation: evaluation
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: answer => {
          this.isSubmitting.set(false);
          if (answer.sessionCompleted) {
            this.finishSession();
          } else {
            this.loadNextQuestion();
          }
        },
        error: () => this.isSubmitting.set(false)
      });
  }

  finishSession(): void {
    this.isLoading.set(true);
    this.isFinishing.set(true);

    this.api.finishSession(this.sessionId())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: session => this.nav.goToStats(session.topicName),
        error: () => {
          this.isLoading.set(false);
          this.isFinishing.set(false);
        }
      });
  }
}
