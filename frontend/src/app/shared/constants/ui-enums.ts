import {LearningMode, SelfEvaluation} from '@core/models/models';

export const LEARNING_MODE: Record<LearningMode, LearningMode> = {
  QUIZ: 'QUIZ',
  FLASHCARD: 'FLASHCARD',
  CODE_REVIEW: 'CODE_REVIEW'
};

export const SELF_EVALUATION: Record<SelfEvaluation, SelfEvaluation> = {
  KNOWN: 'KNOWN',
  UNKNOWN: 'UNKNOWN'
};
