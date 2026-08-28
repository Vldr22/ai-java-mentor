import { ExplanationType } from '@enums/explanation-type';
import { LearningMode } from '@enums/learning-mode';
import { SelfEvaluation } from '@enums/self-evaluation';

/**
 * Режимы, где ответ пользователя оценивает модель.
 * Новый такой режим добавляется сюда - форма запроса у них общая.
 */
export type StreamingMode = LearningMode.QUIZ | LearningMode.CODE_REVIEW;

/**
 * Ответ, который оценивает модель: текст пользователя и режим сессии.
 */
export interface StreamingAnswerRequest {
  questionId: string;
  userAnswer: string;
  mode: StreamingMode;
}

/**
 * Самооценка в режиме карточек - модель не участвует.
 */
export interface FlashcardAnswerRequest {
  questionId: string;
  selfEvaluation: SelfEvaluation;
  mode: LearningMode.FLASHCARD;
}

/**
 * Запрос на отправку ответа. Режим определяет набор полей.
 */
export type AnswerRequest = StreamingAnswerRequest | FlashcardAnswerRequest;

/**
 * Проверяет, что режим оценивается моделью, а не самооценкой.
 * Режимы перечислены явно: утверждение о типе компилятор не проверяет,
 * и правило «всё, кроме карточек» молча пропустило бы новый режим без потока.
 */
export function isStreamingMode(mode: LearningMode): mode is StreamingMode {
  return mode === LearningMode.QUIZ || mode === LearningMode.CODE_REVIEW;
}

/**
 * Блок объяснения в фидбеке: текст или код.
 */
export interface ExplanationBlock {
  type: ExplanationType;
  content: string;
  language?: string;
}

/**
 * Оценка ответа, полученная от AI.
 */
export interface AiFeedback {
  score: number;
  feedback: string;
  explanation: ExplanationBlock[];
}

/**
 * Результат сохранения ответа.
 */
export interface AnswerResponse {
  answerId: string;
  score?: number;
  aiFeedback?: AiFeedback;
  selfEvaluation?: SelfEvaluation;
  sessionCompleted: boolean;
}
