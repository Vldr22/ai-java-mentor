/**
 * Сегменты маршрутов приложения.
 * Единственное место, где заданы пути: и таблица маршрутов, и навигация берут их отсюда.
 */
export enum AppRoute {
  HOME = '',
  SESSION = 'session',
  STATS = 'stats',
  WILDCARD = '**',
}

/**
 * Параметры маршрутов.
 */
export enum RouteParam {
  SESSION_ID = 'id',
  TOPIC_NAME = 'topicName',
}
