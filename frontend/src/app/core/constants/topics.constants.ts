import { TopicName, ContentType } from '@core/models/models';

export interface TopicItem {
  name: TopicName;
  label: string;
  category: string;
  cssClass: string;
  contentTypes: ContentType[];
}

export interface TopicGroup {
  category: string;
  cssClass: string;
  icon: string;
  topics: TopicItem[];
}

export const TOPIC_GROUPS: { category: string; cssClass: string; icon: string }[] = [
  { category: 'Java Core',    cssClass: 'java-core',    icon: 'code'     },
  { category: 'Spring',       cssClass: 'spring',       icon: 'eco'      },
  { category: 'Database',     cssClass: 'database',     icon: 'storage'  },
  { category: 'Architecture', cssClass: 'architecture', icon: 'hub'      },
  { category: 'Tools',        cssClass: 'tools',        icon: 'terminal' },
];

const THEORY: ContentType[] = ['THEORY'];
const THEORY_AND_CODE_REVIEW: ContentType[] = ['THEORY', 'CODE_REVIEW'];

export const TOPICS: TopicItem[] = [
  // Java Core
  { name: 'OOP',                   label: 'OOP & SOLID',             category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'COLLECTIONS',           label: 'Collections',             category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'MULTITHREADING',        label: 'Multithreading',          category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'JVM',                   label: 'JVM',                     category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'GENERICS',              label: 'Generics',                category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'EXCEPTIONS',            label: 'Exceptions',              category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'STREAMS',               label: 'Streams',                 category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'STRINGS',               label: 'Strings',                 category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'COMPARABLE_COMPARATOR', label: 'Comparable & Comparator', category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'WRAPPERS',              label: 'Wrappers & Primitives',   category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'KEYWORDS',              label: 'Keywords',                category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'MODERN_JAVA',           label: 'Modern Java',             category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },
  { name: 'MAVEN',                 label: 'Maven',                   category: 'Java Core',    cssClass: 'java-core',    contentTypes: THEORY                  },

  // Spring
  { name: 'SPRING_CORE',           label: 'Spring Core',             category: 'Spring',       cssClass: 'spring',       contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'SPRING_BOOT',           label: 'Spring Boot',             category: 'Spring',       cssClass: 'spring',       contentTypes: THEORY                  },
  { name: 'SPRING_DATA',           label: 'Spring Data',             category: 'Spring',       cssClass: 'spring',       contentTypes: THEORY                  },
  { name: 'SPRING_SECURITY',       label: 'Spring Security',         category: 'Spring',       cssClass: 'spring',       contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'SPRING_MVC',            label: 'Spring MVC',              category: 'Spring',       cssClass: 'spring',       contentTypes: THEORY                  },
  { name: 'AOP',                   label: 'AOP',                     category: 'Spring',       cssClass: 'spring',       contentTypes: THEORY                  },
  { name: 'SPRING_TESTING',        label: 'Spring Testing',          category: 'Spring',       cssClass: 'spring',       contentTypes: THEORY                  },

  // Database
  { name: 'SQL',                   label: 'SQL',                     category: 'Database',     cssClass: 'database',     contentTypes: THEORY                  },
  { name: 'HIBERNATE',             label: 'Hibernate',               category: 'Database',     cssClass: 'database',     contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'TRANSACTIONS',          label: 'Transactions',            category: 'Database',     cssClass: 'database',     contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'INDEXES',               label: 'Indexes',                 category: 'Database',     cssClass: 'database',     contentTypes: THEORY                  },
  { name: 'MIGRATIONS',            label: 'Migrations',              category: 'Database',     cssClass: 'database',     contentTypes: THEORY                  },
  { name: 'NOSQL',                 label: 'NoSQL',                   category: 'Database',     cssClass: 'database',     contentTypes: THEORY                  },
  { name: 'REDIS',                 label: 'Redis',                   category: 'Database',     cssClass: 'database',     contentTypes: THEORY                  },

  // Architecture
  { name: 'DESIGN_PATTERNS',       label: 'Design Patterns',         category: 'Architecture', cssClass: 'architecture', contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'MICROSERVICES',         label: 'Microservices',           category: 'Architecture', cssClass: 'architecture', contentTypes: THEORY                  },
  { name: 'REST',                  label: 'REST & Web',              category: 'Architecture', cssClass: 'architecture', contentTypes: THEORY_AND_CODE_REVIEW  },
  { name: 'SYSTEM_DESIGN',         label: 'System Design',           category: 'Architecture', cssClass: 'architecture', contentTypes: THEORY                  },
  { name: 'TESTING',               label: 'Testing',                 category: 'Architecture', cssClass: 'architecture', contentTypes: THEORY                  },

  // Tools
  { name: 'DOCKER',                label: 'Docker',                  category: 'Tools',        cssClass: 'tools',        contentTypes: THEORY                  },
  { name: 'GIT',                   label: 'Git',                     category: 'Tools',        cssClass: 'tools',        contentTypes: THEORY                  },
  { name: 'KAFKA',                 label: 'Kafka',                   category: 'Tools',        cssClass: 'tools',        contentTypes: THEORY                  },
  { name: 'CI_CD',                 label: 'CI/CD',                   category: 'Tools',        cssClass: 'tools',        contentTypes: THEORY                  },
  { name: 'LOGGING',               label: 'Logging',                 category: 'Tools',        cssClass: 'tools',        contentTypes: THEORY                  },
];
