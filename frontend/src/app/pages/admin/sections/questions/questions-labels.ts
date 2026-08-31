import { ContentType } from '@enums/content-type';

/**
 * Подписи раздела пула вопросов.
 */
export const QUESTIONS_LABELS = {
  TOPIC: 'Тема',
  CONTENT_TYPE_GROUP: 'Тип контента',
  FULLNESS: 'Наполнение',
  ACTIONS: 'Действие',
  OPEN: 'Открыть',
  CLEAR: 'Очистить',
  EMPTY: 'Пул пуст.',

  CLEAR_TITLE: 'Очистить пул темы?',
  CLEAR_MESSAGE:
    'Вопросы темы будут удалены безвозвратно, вместе с кэшем и рейтингом. ' +
    'Пул наполнится заново при первой сессии по этой теме - это платный вызов модели.',
  CLEAR_CONFIRM: 'Очистить',
  CLEAR_CANCEL: 'Отмена',
  CLEARED: 'Пул темы очищен.',
} as const;

/**
 * Подписи типов контента. Тип требует запись для каждого значения перечисления.
 */
export const CONTENT_TYPE_LABELS: Record<ContentType, string> = {
  [ContentType.THEORY]: 'Теория',
  [ContentType.CODE_REVIEW]: 'Код-ревью',
};

/**
 * Колонки таблицы в порядке отображения.
 */
export const POOL_COLUMNS = ['topicName', 'fullness', 'actions'] as const;

/**
 * Типы контента в порядке переключателя.
 */
export const CONTENT_TYPE_OPTIONS: ContentType[] = Object.values(ContentType);
