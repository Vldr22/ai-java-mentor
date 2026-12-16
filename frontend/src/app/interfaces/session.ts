import { LearningMode } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';
import { SessionStatus } from '@enums/session-status';
import { TopicName } from '@enums/topic-name';

/**
 * Сессия обучения.
 */
export interface Session {
  sessionId: string;
  topicName: TopicName;
  mode: LearningMode;
  sessionLength: SessionLength;

  /** Состояние жизненного цикла: по нему страница выбирает, что делать дальше. */
  status: SessionStatus;

  /** Сколько вопросов уже отвечено, а не запланировано на сессию. */
  totalQuestions: number;

  /** Появляется только у завершённой сессии. */
  averageScore?: number;
}

/**
 * Сводка по отвеченному вопросу в итогах сессии.
 */
export interface AnsweredQuestionSummary {
  questionId: string;
  questionContent: string;
  score: number;
}

/**
 * Итоги завершённой сессии.
 */
export interface SessionResult extends Session {
  answers: AnsweredQuestionSummary[];
}

/**
 * Проверяет, что значение похоже на итоги сессии.
 * Нужна на границе с состоянием перехода: после перезагрузки страницы
 * его восстанавливает браузер, и содержимое там может быть любым.
 */
export function isSessionResult(value: unknown): value is SessionResult {
  if (value === null || typeof value !== 'object') {
    return false;
  }

  const candidate = value as Partial<SessionResult>;

  return (
    typeof candidate.sessionId === 'string' &&
    typeof candidate.mode === 'string' &&
    Array.isArray(candidate.answers)
  );
}
