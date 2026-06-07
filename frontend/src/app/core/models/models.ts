// ===== Enums / Types =====
export type TopicName =
  | 'OOP' | 'COLLECTIONS' | 'MULTITHREADING' | 'JVM'
  | 'GENERICS' | 'EXCEPTIONS' | 'STREAMS'
  | 'SPRING_CORE' | 'SPRING_BOOT' | 'SPRING_DATA' | 'SPRING_SECURITY'
  | 'SQL' | 'HIBERNATE' | 'TRANSACTIONS'
  | 'DESIGN_PATTERNS' | 'MICROSERVICES' | 'REST'
  | 'DOCKER' | 'GIT' | 'KAFKA' | 'REDIS';

export type LearningMode = 'QUIZ' | 'FLASHCARD';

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

export interface Question {
  questionId: string;
  content: string;
  referenceAnswer?: string;
}

export interface TopicStats {
  topicName: string;
  totalSessions: number;
  totalQuestions: number;
  averageScore?: number;
  lastPracticedAt?: string;
}

// ===== Requests =====
export interface AnswerRequest {
  questionId: string;
  userAnswer?: string;
  selfEvaluation?: SelfEvaluation;
}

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
