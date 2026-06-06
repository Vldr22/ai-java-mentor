export const HTTP_ERROR_MESSAGES: Record<number, string> = {
  400: 'Некорректный запрос.',
  404: 'Ресурс не найден.',
  500: 'Ошибка сервера. Попробуй позже.',
  0:   'Нет соединения с сервером.',
};

export const DEFAULT_ERROR_MESSAGE = 'Произошла неизвестная ошибка.';
