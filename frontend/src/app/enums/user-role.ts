/**
 * Роль владельца запроса. Определяется бэкендом по cookie: гость всегда DEMO.
 */
export enum UserRole {
  DEMO = 'DEMO',
  USER = 'USER',
  ADMIN = 'ADMIN',
}
