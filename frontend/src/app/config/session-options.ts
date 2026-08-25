import { LearningMode } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';

/**
 * Режим обучения в интерфейсе выбора.
 */
export interface LearningModeOption {
  mode: LearningMode;
  label: string;
  icon: string;
}

/**
 * Режимы в порядке отображения на главной.
 */
export const LEARNING_MODE_OPTIONS: LearningModeOption[] = [
  {
    mode: LearningMode.QUIZ,
    label: 'Quiz',
    icon: 'bolt'
  },
  {
    mode: LearningMode.FLASHCARD,
    label: 'Flashcard',
    icon: 'style'
  },
  {
    mode: LearningMode.CODE_REVIEW,
    label: 'Code Review',
    icon: 'rate_review'
  },
];

/**
 * Длины сессии в порядке отображения. Подписи не заданы:
 * количество вопросов приходит с бэкенда в клиентской конфигурации.
 */
export const SESSION_LENGTH_OPTIONS: SessionLength[] = [
  SessionLength.SHORT,
  SessionLength.MEDIUM,
  SessionLength.LONG,
];

/**
 * Подписи длины сессии на случай, когда конфигурация с бэкенда недоступна:
 * лучше показать длину словом, чем выдуманное количество вопросов.
 */
export const SESSION_LENGTH_FALLBACK_LABELS: Record<SessionLength, string> = {
  [SessionLength.SHORT]: 'Короткая',
  [SessionLength.MEDIUM]: 'Средняя',
  [SessionLength.LONG]: 'Длинная',
};
