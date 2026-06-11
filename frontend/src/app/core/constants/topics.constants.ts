import { TopicName } from '@core/models/models';

export interface TopicItem {
  name: TopicName;
  label: string;
  category: string;
  cssClass: string;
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

export const TOPICS: TopicItem[] = [
  // Java Core
  { name: 'OOP',                   label: 'OOP & SOLID',             category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'COLLECTIONS',           label: 'Collections',             category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'MULTITHREADING',        label: 'Multithreading',          category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'JVM',                   label: 'JVM',                     category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'GENERICS',              label: 'Generics',                category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'EXCEPTIONS',            label: 'Exceptions',              category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'STREAMS',               label: 'Streams',                 category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'STRINGS',               label: 'Strings',                 category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'COMPARABLE_COMPARATOR', label: 'Comparable & Comparator', category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'WRAPPERS',              label: 'Wrappers & Primitives',   category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'KEYWORDS',              label: 'Keywords',                category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'MODERN_JAVA',           label: 'Modern Java',             category: 'Java Core',    cssClass: 'java-core'    },
  { name: 'MAVEN',                 label: 'Maven',                   category: 'Java Core',    cssClass: 'java-core'    },

  // Spring
  { name: 'SPRING_CORE',           label: 'Spring Core',             category: 'Spring',       cssClass: 'spring'       },
  { name: 'SPRING_BOOT',           label: 'Spring Boot',             category: 'Spring',       cssClass: 'spring'       },
  { name: 'SPRING_DATA',           label: 'Spring Data',             category: 'Spring',       cssClass: 'spring'       },
  { name: 'SPRING_SECURITY',       label: 'Spring Security',         category: 'Spring',       cssClass: 'spring'       },
  { name: 'SPRING_MVC',            label: 'Spring MVC',              category: 'Spring',       cssClass: 'spring'       },
  { name: 'AOP',                   label: 'AOP',                     category: 'Spring',       cssClass: 'spring'       },
  { name: 'SPRING_TESTING',        label: 'Spring Testing',          category: 'Spring',       cssClass: 'spring'       },

  // Database
  { name: 'SQL',                   label: 'SQL',                     category: 'Database',     cssClass: 'database'     },
  { name: 'HIBERNATE',             label: 'Hibernate',               category: 'Database',     cssClass: 'database'     },
  { name: 'TRANSACTIONS',          label: 'Transactions',            category: 'Database',     cssClass: 'database'     },
  { name: 'INDEXES',               label: 'Indexes',                 category: 'Database',     cssClass: 'database'     },
  { name: 'MIGRATIONS',            label: 'Migrations',              category: 'Database',     cssClass: 'database'     },
  { name: 'NOSQL',                 label: 'NoSQL',                   category: 'Database',     cssClass: 'database'     },
  { name: 'REDIS',                 label: 'Redis',                   category: 'Database',     cssClass: 'database'     },

  // Architecture
  { name: 'DESIGN_PATTERNS',       label: 'Design Patterns',         category: 'Architecture', cssClass: 'architecture' },
  { name: 'MICROSERVICES',         label: 'Microservices',           category: 'Architecture', cssClass: 'architecture' },
  { name: 'REST',                  label: 'REST',                    category: 'Architecture', cssClass: 'architecture' },
  { name: 'SYSTEM_DESIGN',         label: 'System Design',           category: 'Architecture', cssClass: 'architecture' },
  { name: 'TESTING',               label: 'Testing',                 category: 'Architecture', cssClass: 'architecture' },

  // Tools
  { name: 'DOCKER',                label: 'Docker',                  category: 'Tools',        cssClass: 'tools'        },
  { name: 'GIT',                   label: 'Git',                     category: 'Tools',        cssClass: 'tools'        },
  { name: 'KAFKA',                 label: 'Kafka',                   category: 'Tools',        cssClass: 'tools'        },
  { name: 'CI_CD',                 label: 'CI/CD',                   category: 'Tools',        cssClass: 'tools'        },
  { name: 'LOGGING',               label: 'Logging',                 category: 'Tools',        cssClass: 'tools'        },
];
