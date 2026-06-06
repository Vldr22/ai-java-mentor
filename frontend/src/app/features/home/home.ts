import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ApiService } from '@core/services/api.service';
import { NavigationService } from '@core/services/navigation.service';
import { TopicName, LearningMode } from '@core/models/models';
import { TopicGroup } from '@core/constants/topics.constants';
import { buildTopicGroups } from '@shared/utils/topic.utils';

const LEARNING_MODE = {
  QUIZ: 'QUIZ' as LearningMode,
  FLASHCARD: 'FLASHCARD' as LearningMode
};

@Component({
  selector: 'ajm-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class HomeComponent {
  private readonly api = inject(ApiService);
  private readonly nav = inject(NavigationService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly LearningMode = LEARNING_MODE;

  protected readonly isLoading = signal(false);
  protected readonly selectedMode = signal<LearningMode>('QUIZ');
  protected readonly topicGroups: TopicGroup[] = buildTopicGroups();

  protected selectMode(mode: LearningMode): void {
    this.selectedMode.set(mode);
  }

  protected startSession(topicName: TopicName): void {
    this.isLoading.set(true);

    this.api.createSession(topicName, this.selectedMode())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: session => this.nav.goToSession(session.sessionId, session.mode),
        error: () => this.isLoading.set(false)
      });
  }
}
