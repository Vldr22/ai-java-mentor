/**
 * Иконки действий и состояний. Имена из набора Material Symbols.
 *
 * Иконки, привязанные к данным - режимам обучения и категориям тем, -
 * лежат в своих справочниках: там они часть описания, а не действия.
 */
export const AppIcon = {
  BACK: 'arrow_back',
  NEXT: 'arrow_forward',
  SEND: 'send',
  FINISH_SESSION: 'flag',
  LEAVE_SESSION: 'logout',
  STOP_SESSION: 'stop_circle',
  RESTART: 'refresh',
  REVEAL: 'visibility',
  HIDE: 'visibility_off',
  /** Вход по ключу: стрелка «login» читается как выход, поэтому здесь сам ключ. */
  LOGIN: 'key',
  LOGOUT: 'logout',
  ADMIN_PANEL: 'admin_panel_settings',
  KNOWN: 'check_circle',
  UNKNOWN: 'cancel',
  FAILED: 'error_outline',
  DISCONNECTED: 'link_off',
} as const;
