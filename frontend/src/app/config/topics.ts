import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';

/**
 * Категория тем: определяет группу на главной, её иконку и цветовое оформление.
 */
export interface TopicCategory {
  /** Постоянный идентификатор группы; по нему список различает элементы при перерисовке. */
  id: string;

  label: string;
  icon: string;
  cssClass: string;
}

/**
 * Тема в интерфейсе выбора.
 */
export interface TopicOption {
  name: TopicName;
  label: string;
  category: TopicCategory;
  contentTypes: ContentType[];
}

/**
 * Описание темы без её имени - имя задаётся ключом справочника,
 * поэтому разойтись эти два значения не могут.
 */
type TopicDescription = Omit<TopicOption, 'name'>;

const THEORY_ONLY: ContentType[] = [ContentType.THEORY];
const THEORY_AND_CODE_REVIEW: ContentType[] = [ContentType.THEORY, ContentType.CODE_REVIEW];

/**
 * Категории в порядке отображения.
 */
export const TOPIC_CATEGORIES = {
  JAVA_CORE: {
    id: 'java-core',
    label: 'Java Core',
    icon: 'code',
    cssClass: 'java-core',
  },
  SPRING: {
    id: 'spring',
    label: 'Spring',
    icon: 'eco',
    cssClass: 'spring',
  },
  DATABASE: {
    id: 'database',
    label: 'Database',
    icon: 'storage',
    cssClass: 'database',
  },
  ARCHITECTURE: {
    id: 'architecture',
    label: 'Architecture',
    icon: 'hub',
    cssClass: 'architecture',
  },
  TOOLS: {
    id: 'tools',
    label: 'Tools',
    icon: 'terminal',
    cssClass: 'tools',
  },
} as const satisfies Record<string, TopicCategory>;

/**
 * Описания всех тем. Тип требует запись для каждого значения перечисления:
 * тема, добавленная на бэкенде, не соберётся, пока ей не задали подпись и категорию.
 * Набор для код-ревью зеркалит секцию code-review в topics.yml.
 */
const TOPICS: Record<TopicName, TopicDescription> = {
  // Java Core
  [TopicName.OOP]: {
    label: 'OOP & SOLID',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.COLLECTIONS]: {
    label: 'Collections',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.MULTITHREADING]: {
    label: 'Multithreading',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.JVM]: {
    label: 'JVM',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.GENERICS]: {
    label: 'Generics',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.EXCEPTIONS]: {
    label: 'Exceptions',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.STREAMS]: {
    label: 'Streams',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.STRINGS]: {
    label: 'Strings',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.COMPARABLE_COMPARATOR]: {
    label: 'Comparable & Comparator',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.WRAPPERS]: {
    label: 'Wrappers & Primitives',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.KEYWORDS]: {
    label: 'Keywords',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.MODERN_JAVA]: {
    label: 'Modern Java',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.MAVEN]: {
    label: 'Maven',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY,
  },

  // Spring
  [TopicName.SPRING_CORE]: {
    label: 'Spring Core',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.SPRING_BOOT]: {
    label: 'Spring Boot',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.SPRING_DATA]: {
    label: 'Spring Data',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.SPRING_SECURITY]: {
    label: 'Spring Security',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.SPRING_MVC]: {
    label: 'Spring MVC',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.AOP]: {
    label: 'AOP',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.SPRING_TESTING]: {
    label: 'Spring Testing',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY,
  },

  // Database
  [TopicName.SQL]: {
    label: 'SQL',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.HIBERNATE]: {
    label: 'Hibernate',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.TRANSACTIONS]: {
    label: 'Transactions',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.INDEXES]: {
    label: 'Indexes',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.MIGRATIONS]: {
    label: 'Migrations',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.NOSQL]: {
    label: 'NoSQL',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.REDIS]: {
    label: 'Redis',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY,
  },

  // Architecture
  [TopicName.DESIGN_PATTERNS]: {
    label: 'Design Patterns',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.MICROSERVICES]: {
    label: 'Microservices',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.REST]: {
    label: 'REST & Web',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_AND_CODE_REVIEW,
  },
  [TopicName.SYSTEM_DESIGN]: {
    label: 'System Design',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.TESTING]: {
    label: 'Testing',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_ONLY,
  },

  // Tools
  [TopicName.DOCKER]: {
    label: 'Docker',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.GIT]: {
    label: 'Git',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.KAFKA]: {
    label: 'Kafka',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.CI_CD]: {
    label: 'CI/CD',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY,
  },
  [TopicName.LOGGING]: {
    label: 'Logging',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY,
  },
};

/**
 * Темы в порядке отображения - он совпадает с порядком объявления в справочнике.
 */
export const TOPIC_OPTIONS: TopicOption[] = Object.entries(TOPICS).map(([name, description]) => ({
  name: name as TopicName,
  ...description,
}));

/**
 * Подпись темы. Если бэкенд назовёт тему, которой нет в справочнике, показывается
 * её имя как есть - лучше, чем пустая ячейка.
 */
export function topicLabelOf(topicName: TopicName): string {
  return TOPICS[topicName]?.label ?? topicName;
}
