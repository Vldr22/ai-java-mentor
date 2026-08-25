import { LearningMode } from '@enums/learning-mode';
import { SessionLength } from '@enums/session-length';
import { TopicName } from '@enums/topic-name';

/**
 * Сессия обучения.
 */
export interface Session {
  sessionId: string;
  topicName: TopicName;
  mode: LearningMode;
  sessionLength?: SessionLength;

  /** Сколько вопросов уже отвечено, а не запланировано на сессию. */
  totalQuestions: number;

  averageScore?: number;
  message?: string;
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
