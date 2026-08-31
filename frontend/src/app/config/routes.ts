/**
 * Сегменты маршрутов приложения.
 * Единственное место, где заданы пути: и таблица маршрутов, и навигация берут их отсюда.
 */
export enum AppRoute {
  HOME = '',
  SESSION = 'session',
  STATS = 'stats',
  LOGIN = 'login',
  ADMIN = 'admin',
  WILDCARD = '**',
}

/**
 * Разделы панели администратора. Вложены в {@link AppRoute.ADMIN}.
 */
export enum AdminRoute {
  USAGE = 'usage',
  KEYS = 'keys',
  QUESTIONS = 'questions',
}

/**
 * Параметры маршрутов.
 */
export enum RouteParam {
  SESSION_ID = 'id',
  TOPIC_NAME = 'topicName',
}

/**
 * Параметры в строке запроса.
 */
export enum RouteQueryParam {
  RETURN_URL = 'returnUrl',
}
