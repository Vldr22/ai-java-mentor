import { ContentType } from '@enums/content-type';
import { TopicName } from '@enums/topic-name';

/**
 * Категория тем: определяет группу на главной, её иконку и цветовое оформление.
 */
export interface TopicCategory {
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

const THEORY_ONLY: ContentType[] = [ContentType.THEORY];
const THEORY_AND_CODE_REVIEW: ContentType[] = [ContentType.THEORY, ContentType.CODE_REVIEW];

/**
 * Категории в порядке отображения.
 */
export const TOPIC_CATEGORIES = {
  JAVA_CORE: {
    label: 'Java Core',
    icon: 'code',
    cssClass: 'java-core'
  },
  SPRING: {
    label: 'Spring',
    icon: 'eco',
    cssClass: 'spring'
  },
  DATABASE: {
    label: 'Database',
    icon: 'storage',
    cssClass: 'database'
  },
  ARCHITECTURE: {
    label: 'Architecture',
    icon: 'hub',
    cssClass: 'architecture'
  },
  TOOLS: {
    label: 'Tools',
    icon: 'terminal',
    cssClass: 'tools'
  },
} as const satisfies Record<string, TopicCategory>;

/**
 * Темы с подписями и поддерживаемыми типами контента.
 * Состав тем зеркалит бэкенд, набор для код-ревью - секцию code-review в topics.yml.
 */
export const TOPIC_OPTIONS: TopicOption[] = [
  // Java Core
  {
    name: TopicName.OOP,
    label: 'OOP & SOLID',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.COLLECTIONS,
    label: 'Collections',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.MULTITHREADING,
    label: 'Multithreading',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.JVM,
    label: 'JVM',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.GENERICS,
    label: 'Generics',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.EXCEPTIONS,
    label: 'Exceptions',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.STREAMS,
    label: 'Streams',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.STRINGS,
    label: 'Strings',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.COMPARABLE_COMPARATOR,
    label: 'Comparable & Comparator',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.WRAPPERS,
    label: 'Wrappers & Primitives',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.KEYWORDS,
    label: 'Keywords',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.MODERN_JAVA,
    label: 'Modern Java',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.MAVEN,
    label: 'Maven',
    category: TOPIC_CATEGORIES.JAVA_CORE,
    contentTypes: THEORY_ONLY
  },

  // Spring
  {
    name: TopicName.SPRING_CORE,
    label: 'Spring Core',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.SPRING_BOOT,
    label: 'Spring Boot',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.SPRING_DATA,
    label: 'Spring Data',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.SPRING_SECURITY,
    label: 'Spring Security',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.SPRING_MVC,
    label: 'Spring MVC',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.AOP,
    label: 'AOP',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.SPRING_TESTING,
    label: 'Spring Testing',
    category: TOPIC_CATEGORIES.SPRING,
    contentTypes: THEORY_ONLY
  },

  // Database
  {
    name: TopicName.SQL,
    label: 'SQL',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.HIBERNATE,
    label: 'Hibernate',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.TRANSACTIONS,
    label: 'Transactions',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.INDEXES,
    label: 'Indexes',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.MIGRATIONS,
    label: 'Migrations',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.NOSQL,
    label: 'NoSQL',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.REDIS,
    label: 'Redis',
    category: TOPIC_CATEGORIES.DATABASE,
    contentTypes: THEORY_ONLY
  },

  // Architecture
  {
    name: TopicName.DESIGN_PATTERNS,
    label: 'Design Patterns',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.MICROSERVICES,
    label: 'Microservices',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.REST,
    label: 'REST & Web',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_AND_CODE_REVIEW
  },
  {
    name: TopicName.SYSTEM_DESIGN,
    label: 'System Design',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.TESTING,
    label: 'Testing',
    category: TOPIC_CATEGORIES.ARCHITECTURE,
    contentTypes: THEORY_ONLY
  },

  // Tools
  {
    name: TopicName.DOCKER,
    label: 'Docker',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.GIT,
    label: 'Git',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.KAFKA,
    label: 'Kafka',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.CI_CD,
    label: 'CI/CD',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY
  },
  {
    name: TopicName.LOGGING,
    label: 'Logging',
    category: TOPIC_CATEGORIES.TOOLS,
    contentTypes: THEORY_ONLY
  },
];
