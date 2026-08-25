import { inject, Injectable, signal, DestroyRef, computed } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ApiService } from '@core/services/api.service';
import { NavigationService } from '@core/services/navigation.service';
import { SseEvent } from '@core/services/sse.service';
import { Question, SelfEvaluation, LearningMode, SessionLength } from '@core/models/models';

type SessionView = 'loading' | 'question' | 'finishing' | 'error';

@Injectable()
export class SessionStateService {
  private readonly api = inject(ApiService);
  private readonly nav = inject(NavigationService);
  private readonly destroyRef = inject(DestroyRef);

  // ===== State =====
  readonly view = signal<SessionView>('loading');
  readonly sessionId = signal<string>('');
  readonly sessionMode = signal<LearningMode>('QUIZ');
  readonly sessionLength = signal<SessionLength>('MEDIUM');
  readonly questionNumber = signal(0);

  readonly question = signal<Question | null>(null);
  readonly streamingText = signal('');
  readonly isStreaming = signal(false);
  readonly isSubmitting = signal(false);
  readonly isSessionCompleted = signal(false);
  readonly answeredCount = signal(0);

  // ===== Computed =====
  readonly contentType = computed(() =>
    this.sessionMode() === 'CODE_REVIEW' ? 'CODE_REVIEW' : 'THEORY');

  readonly maxQuestions = computed(() => {
    const isCodeReview = this.sessionMode() === 'CODE_REVIEW';
    const map: Record<SessionLength, number> = isCodeReview
      ? { SHORT: 3, MEDIUM: 5, LONG: 8 }
      : { SHORT: 5, MEDIUM: 10, LONG: 20 };
    return map[this.sessionLength()];
  });

  // ===== Actions =====
  init(sessionId: string, mode: LearningMode, sessionLength: SessionLength): void {
    this.sessionId.set(sessionId);
    this.sessionMode.set(mode);
    this.sessionLength.set(sessionLength);
    this.prepareSession();
  }

  loadNextQuestion(): void {
    if (this.isSessionCompleted()) {
      this.finishSession();
      return;
    }

    this.view.set('loading');
    this.streamingText.set('');
    this.isStreaming.set(false);
    this.questionNumber.update(n => n + 1);

    this.api.getNextQuestion(this.sessionId())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: question => {
          this.question.set(question);
          this.view.set('question');
        },
        error: () => this.view.set('question')
      });
  }

  streamAnswer(userAnswer: string): void {
    if (!this.question() || !userAnswer.trim()) return;

    this.isSubmitting.set(true);
    this.streamingText.set('');
    this.isStreaming.set(true);

    const mode = this.sessionMode();
    this.api.submitAnswerStream(this.sessionId(), {
      questionId: this.question()!.questionId,
      userAnswer,
      mode: mode === 'CODE_REVIEW' ? 'CODE_REVIEW' : 'QUIZ'
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (event: SseEvent) => {
          if (event.chunk) {
            this.streamingText.update(text => text + event.chunk);
          } else if (event.complete) {
            this.isSubmitting.set(false);
            this.isStreaming.set(false);
            this.isSessionCompleted.set(event.complete.sessionCompleted);
            this.answeredCount.update(n => n + 1);
          }
        },
        error: () => {
          this.isSubmitting.set(false);
          this.isStreaming.set(false);
        }
      });
  }

  submitSelfEvaluation(evaluation: SelfEvaluation): void {
    if (!this.question()) return;

    this.isSubmitting.set(true);

    this.api.submitAnswer(this.sessionId(), {
      questionId: this.question()!.questionId,
      selfEvaluation: evaluation,
      mode: 'FLASHCARD'
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: answer => {
          this.isSubmitting.set(false);
          this.answeredCount.update(n => n + 1);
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
    this.view.set('finishing');

    this.api.finishSession(this.sessionId())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: session => this.nav.goToStats(session.topicName, this.contentType(), session),
        error: () => this.view.set('question')
      });
  }

  private prepareSession(): void {
    this.view.set('loading');

    this.api.prepareSession(this.sessionId())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => this.loadNextQuestion(),
        error: () => this.view.set('error')
      });
  }
}
