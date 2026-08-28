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
 * Описание каждого режима. Тип требует запись для всех значений перечисления:
 * добавленный режим не соберётся, пока ему не задали подпись и иконку.
 */
const LEARNING_MODES: Record<LearningMode, LearningModeOption> = {
  [LearningMode.QUIZ]: {
    mode: LearningMode.QUIZ,
    label: 'Quiz',
    icon: 'bolt',
  },
  [LearningMode.FLASHCARD]: {
    mode: LearningMode.FLASHCARD,
    label: 'Flashcard',
    icon: 'style',
  },
  [LearningMode.CODE_REVIEW]: {
    mode: LearningMode.CODE_REVIEW,
    label: 'Code Review',
    icon: 'rate_review',
  },
};

/**
 * Режимы в порядке отображения на главной - он совпадает с порядком объявления.
 */
export const LEARNING_MODE_OPTIONS: LearningModeOption[] = Object.values(LEARNING_MODES);

/**
 * Длины сессии в порядке отображения. Подписи не заданы:
 * количество вопросов приходит с бэкенда в клиентской конфигурации.
 */
export const SESSION_LENGTH_OPTIONS: SessionLength[] = Object.values(SessionLength);

/**
 * Подписи длины сессии на случай, когда конфигурация с бэкенда недоступна:
 * лучше показать длину словом, чем выдуманное количество вопросов.
 */
export const SESSION_LENGTH_FALLBACK_LABELS: Record<SessionLength, string> = {
  [SessionLength.SHORT]: 'Короткая',
  [SessionLength.MEDIUM]: 'Средняя',
  [SessionLength.LONG]: 'Длинная',
};
