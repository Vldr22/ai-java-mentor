import { UserRole } from '@enums/user-role';

/**
 * Подписи полосы управления учётной записью.
 */
export const SHELL_LABELS = {
  LOGIN: 'Войти',
  LOGOUT: 'Выйти',
  ADMIN_PANEL: 'Панель',
} as const;

/**
 * Короткая метка роли. Гостю не показывается - ему в полосе предлагается вход.
 */
export const ROLE_LABELS: Record<UserRole, string> = {
  [UserRole.DEMO]: 'Демо',
  [UserRole.USER]: 'Ключ',
  [UserRole.ADMIN]: 'Админ',
};
