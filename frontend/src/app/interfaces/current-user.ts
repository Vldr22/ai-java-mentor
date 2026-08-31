import { UserRole } from '@enums/user-role';

/**
 * Владелец текущего запроса. Роль приходит с бэкенда: cookie помечена httpOnly,
 * и прочитать её самостоятельно приложение не может.
 */
export interface CurrentUser {
  role: UserRole;
}
