import { AccessKeyStatus } from '@enums/access-key-status';

/**
 * Подписи раздела ключей доступа.
 */
export const KEYS_LABELS = {
  CREATE_TITLE: 'Новый ключ',
  DESCRIPTION_FIELD: 'Для кого выдан',
  DESCRIPTION_HINT: 'Заметка для вас: владелец её не видит.',
  DESCRIPTION_REQUIRED: 'Укажите, для кого выдан ключ.',
  DESCRIPTION_TOO_LONG: 'Описание длиннее допустимого.',
  CREATE: 'Создать',
  CREATING: 'Создаём...',

  CREATED_TITLE: 'Ключ создан',
  CREATED_WARNING: 'Скопируйте сейчас - показать его ещё раз нельзя, в базе хранится только хэш.',
  COPY: 'Скопировать',
  COPIED: 'Ключ скопирован.',
  COPY_FAILED: 'Не удалось скопировать. Выделите ключ и скопируйте вручную.',
  DISMISS: 'Понятно',

  DESCRIPTION: 'Для кого',
  STATUS: 'Статус',
  CREATED_AT: 'Создан',
  ACTIONS: 'Действие',
  DEACTIVATE: 'Отключить',
  ACTIVATE: 'Включить',
  EMPTY: 'Ключей пока нет.',

  DEACTIVATE_TITLE: 'Отключить ключ?',
  DEACTIVATE_MESSAGE:
    'Владелец потеряет доступ сразу: выданные ему токены перестанут действовать. ' +
    'Ключ можно включить обратно, но входить придётся заново.',
  DEACTIVATE_CONFIRM: 'Отключить',
  DEACTIVATE_CANCEL: 'Отмена',
} as const;

/**
 * Подписи статусов. Тип требует запись для каждого значения перечисления.
 */
export const KEY_STATUS_LABELS: Record<AccessKeyStatus, string> = {
  [AccessKeyStatus.ACTIVE]: 'Активен',
  [AccessKeyStatus.INACTIVE]: 'Отключён',
};

/**
 * Предел длины описания. Повторяет `@Size` на бэкенде: источник истины там,
 * здесь - чтобы не гонять запрос ради отказа.
 */
export const DESCRIPTION_MAX_LENGTH = 100;

/**
 * Колонки таблицы в порядке отображения.
 */
export const KEYS_COLUMNS = ['description', 'status', 'createdAt', 'actions'] as const;
