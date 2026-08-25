import { ExplanationType } from '@enums/explanation-type';
import { LearningMode } from '@enums/learning-mode';
import { SelfEvaluation } from '@enums/self-evaluation';

/**
 * Ответ на вопрос в режиме квиза.
 */
export interface QuizAnswerRequest {
  questionId: string;
  userAnswer: string;
  mode: LearningMode.QUIZ;
}

/**
 * Самооценка в режиме карточек.
 */
export interface FlashcardAnswerRequest {
  questionId: string;
  selfEvaluation: SelfEvaluation;
  mode: LearningMode.FLASHCARD;
}

/**
 * Разбор блока кода в режиме код-ревью.
 */
export interface CodeReviewAnswerRequest {
  questionId: string;
  userAnswer: string;
  mode: LearningMode.CODE_REVIEW;
}

/**
 * Запрос на отправку ответа. Режим определяет набор полей.
 */
export type AnswerRequest = QuizAnswerRequest | FlashcardAnswerRequest | CodeReviewAnswerRequest;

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
  sessionCompleted?: boolean;
  message?: string;
}
