import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MarkdownPipe } from '@shared/pipes/markdown.pipe';

/**
 * Что показывает диалог: заголовок пула и содержимое вопроса как есть.
 */
export interface QuestionDialogData {
  title: string;
  content: string;
}

const DIALOG_LABELS = {
  CLOSE: 'Закрыть',
} as const;

/**
 * Просмотр вопроса целиком. В таблице содержимое обрезано, а у код-ревью это
 * блок кода - его надо показывать размеченным, как в сессии.
 */
@Component({
  selector: 'ajm-question-dialog',
  templateUrl: './question-dialog.html',
  styleUrl: './question-dialog.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MatButtonModule, MatDialogModule, MarkdownPipe],
})
export class QuestionDialog {
  protected readonly data = inject<QuestionDialogData>(MAT_DIALOG_DATA);
  protected readonly labels = DIALOG_LABELS;
}
