import { LearningMode } from '@enums/learning-mode';

const STATS_NOT_SAVED = 'Прогресс этой сессии не сохранится в статистику.';
const RESULTS_NOT_SHOWN = 'Итоги сессии не будут показаны.';

/**
 * Цена обрыва сессии разная по режимам: в карточках самооценка в статистику не идёт,
 * теряется только итоговая страница с разбором пройденного.
 */
export const LEAVE_MESSAGES: Record<LearningMode, string> = {
  [LearningMode.QUIZ]: STATS_NOT_SAVED,
  [LearningMode.CODE_REVIEW]: STATS_NOT_SAVED,
  [LearningMode.FLASHCARD]: RESULTS_NOT_SHOWN,
};

/**
 * Подписи на странице сессии.
 */
export const SESSION_LABELS = {
  ANSWER_PLACEHOLDER: 'Напишите свой ответ...',
  SUBMIT: 'Отправить',
  SUBMITTING: 'Отправляем...',
  NEXT_QUESTION: 'Следующий вопрос',
  FINISH_SESSION: 'Завершить сессию',
  QUESTION_BADGE: 'Вопрос',
  PREPARING: 'Готовим вопросы...',
  RESTORING: 'Восстанавливаем сессию...',
  LOADING_QUESTION: 'Загружаем вопрос...',
  FINISHING: 'Завершаем сессию...',
  FAILED: 'Не удалось продолжить сессию. Попробуйте ещё раз.',
  INTERRUPTED: 'Соединение прервалось, оценка может быть неполной. Ответ обрабатывается на сервере.',
  BACK_HOME: 'На главную',
  LEAVE: 'Прервать сессию',
  FINISH: 'Завершить',
  LEAVE_TITLE: 'Прервать сессию?',
  LEAVE_CONFIRM: 'Прервать',
  LEAVE_CANCEL: 'Отмена',
} as const;
