import { QuestionSortBy } from '@enums/question-sort-by';

/**
 * Подписи списка вопросов темы.
 */
export const TOPIC_QUESTIONS_LABELS = {
  BACK: 'К обзору пула',
  SEARCH: 'Поиск по содержимому',
  CONTENT: 'Вопрос',
  USED_COUNT: 'Выдан раз',
  BEST_SCORE: 'Лучший балл',
  CREATED_AT: 'Создан',
  ACTIONS: 'Действие',
  OPEN: 'Показать вопрос целиком',
  DELETE: 'Удалить',
  EMPTY: 'Вопросов не найдено.',
  NO_SCORE: '—',

  DELETE_TITLE: 'Удалить вопрос?',
  DELETE_MESSAGE:
    'Вопрос удалится безвозвратно - из базы, кэша и рейтинга. ' +
    'Сессии, где он уже задавался, сохранятся: ответы хранят своё содержимое.',
  DELETE_CONFIRM: 'Удалить',
  DELETE_CANCEL: 'Отмена',
  DELETED: 'Вопрос удалён.',
} as const;

/**
 * Колонки таблицы в порядке отображения.
 */
export const QUESTION_COLUMNS = [
  'content',
  'usedCount',
  'bestScore',
  'createdAt',
  'actions',
] as const;

/**
 * Колонка таблицы -> поле сортировки бэкенда. Сортируемы только эти три:
 * остальные он не примет.
 */
export const SORTABLE_COLUMNS: Record<string, QuestionSortBy> = {
  usedCount: QuestionSortBy.USED_COUNT,
  bestScore: QuestionSortBy.BEST_SCORE,
  createdAt: QuestionSortBy.CREATED_AT,
};

export const DEFAULT_SORT_COLUMN = 'createdAt';
export const DEFAULT_PAGE_SIZE = 20;
export const PAGE_SIZE_OPTIONS = [20, 50, 100];

/** Задержка перед запросом после ввода: печатают быстрее, чем отвечает сервер. */
export const SEARCH_DEBOUNCE_MS = 400;

/** Диалогу нужна ширина: в код-ревью внутри вопроса лежит блок кода. */
export const QUESTION_DIALOG_WIDTH = '820px';
export const QUESTION_DIALOG_MAX_WIDTH = '92vw';
