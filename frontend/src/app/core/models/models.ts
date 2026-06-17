// ===== Enums / Types =====
export type TopicName =
// Java Core
  | 'OOP' | 'COLLECTIONS' | 'MULTITHREADING' | 'JVM'
  | 'GENERICS' | 'EXCEPTIONS' | 'STREAMS'
  | 'STRINGS' | 'COMPARABLE_COMPARATOR' | 'WRAPPERS'
  | 'KEYWORDS' | 'MODERN_JAVA' | 'MAVEN'

  // Spring
  | 'SPRING_CORE' | 'SPRING_BOOT' | 'SPRING_DATA' | 'SPRING_SECURITY'
  | 'SPRING_MVC' | 'AOP' | 'SPRING_TESTING'

  // Database
  | 'SQL' | 'HIBERNATE' | 'TRANSACTIONS'
  | 'INDEXES' | 'MIGRATIONS' | 'NOSQL' | 'LOGGING'

  // Architecture
  | 'DESIGN_PATTERNS' | 'MICROSERVICES' | 'REST' | 'SYSTEM_DESIGN' | 'TESTING'

  // Tools
  | 'DOCKER' | 'GIT' | 'KAFKA' | 'REDIS' | 'CI_CD' | 'KUBERNETES';

export type ContentType = 'THEORY' | 'CODE_REVIEW';

export type LearningMode = 'QUIZ' | 'FLASHCARD' | 'CODE_REVIEW';

export type SessionLength = 'SHORT' | 'MEDIUM' | 'LONG';

export type SelfEvaluation = 'KNOWN' | 'UNKNOWN';

// ===== Common =====
export interface ProblemDetail {
  title?: string;
  detail?: string;
  status?: number;
}

export interface CommonResponse<T> {
  data: T;
  status: string;
  problemDetail?: ProblemDetail;
  timestamp: string;
}

// ===== Domain =====
export interface Session {
  sessionId: string;
  topicName: TopicName;
  mode: LearningMode;
  sessionLength?: SessionLength;
  totalQuestions: number;
  averageScore?: number;
  message?: string;
}

export interface AnsweredQuestionSummary {
  questionId: string;
  questionContent: string;
  score: number;
}

export interface SessionResult extends Session {
  answers: AnsweredQuestionSummary[];
}

export interface Question {
  questionId: string;
  content: string;
  contentType: ContentType;
  referenceAnswer?: string;
}

export interface TopicStats {
  topicName: string;
  contentType: ContentType;
  totalSessions: number;
  totalQuestions: number;
  averageScore?: number;
  lastPracticedAt?: string;
}

export interface ClientConfig {
  maxAnswerLength: number;
}

// ===== Requests =====
export interface QuizAnswerRequest {
  questionId: string;
  userAnswer: string;
  mode: 'QUIZ';
}

export interface FlashcardAnswerRequest {
  questionId: string;
  selfEvaluation: SelfEvaluation;
  mode: 'FLASHCARD';
}

export interface CodeReviewAnswerRequest {
  questionId: string;
  userAnswer: string;
  mode: 'CODE_REVIEW';
}

export type AnswerRequest = QuizAnswerRequest | FlashcardAnswerRequest | CodeReviewAnswerRequest;

// ===== Responses =====
export interface ExplanationBlock {
  type: 'text' | 'code';
  content: string;
  language?: string;
}

export interface AiFeedbackResponse {
  score: number;
  feedback: string;
  explanation: ExplanationBlock[];
}

export interface AnswerResponse {
  answerId: string;
  score?: number;
  aiFeedback?: AiFeedbackResponse;
  selfEvaluation?: SelfEvaluation;
  sessionCompleted?: boolean;
  message?: string;
}

// ===== Notifications =====
export type NotificationType = 'success' | 'error' | 'info' | 'warning';

export interface Notification {
  id: number;
  type: NotificationType;
  message: string;
}
