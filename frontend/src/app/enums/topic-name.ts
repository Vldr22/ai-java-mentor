/**
 * Темы для подготовки к Java-собеседованию.
 * Состав и порядок зеркалят одноимённое перечисление на бэкенде.
 */
export enum TopicName {
  // Java Core
  OOP = 'OOP',
  COLLECTIONS = 'COLLECTIONS',
  MULTITHREADING = 'MULTITHREADING',
  JVM = 'JVM',
  GENERICS = 'GENERICS',
  EXCEPTIONS = 'EXCEPTIONS',
  STREAMS = 'STREAMS',
  STRINGS = 'STRINGS',
  COMPARABLE_COMPARATOR = 'COMPARABLE_COMPARATOR',
  WRAPPERS = 'WRAPPERS',
  KEYWORDS = 'KEYWORDS',
  MODERN_JAVA = 'MODERN_JAVA',
  MAVEN = 'MAVEN',

  // Spring
  SPRING_CORE = 'SPRING_CORE',
  SPRING_BOOT = 'SPRING_BOOT',
  SPRING_DATA = 'SPRING_DATA',
  SPRING_SECURITY = 'SPRING_SECURITY',
  SPRING_MVC = 'SPRING_MVC',
  AOP = 'AOP',
  SPRING_TESTING = 'SPRING_TESTING',

  // Database
  SQL = 'SQL',
  HIBERNATE = 'HIBERNATE',
  TRANSACTIONS = 'TRANSACTIONS',
  INDEXES = 'INDEXES',
  MIGRATIONS = 'MIGRATIONS',
  NOSQL = 'NOSQL',
  REDIS = 'REDIS',

  // Architecture
  DESIGN_PATTERNS = 'DESIGN_PATTERNS',
  MICROSERVICES = 'MICROSERVICES',
  REST = 'REST',
  SYSTEM_DESIGN = 'SYSTEM_DESIGN',
  TESTING = 'TESTING',

  // Tools
  DOCKER = 'DOCKER',
  GIT = 'GIT',
  KAFKA = 'KAFKA',
  CI_CD = 'CI_CD',
  LOGGING = 'LOGGING',
}

/**
 * Проверяет, что значение - известная тема.
 * Нужна на границе с внешним миром: тема приходит из адреса страницы.
 */
export function isTopicName(value: unknown): value is TopicName {
  return Object.values(TopicName).includes(value as TopicName);
}
