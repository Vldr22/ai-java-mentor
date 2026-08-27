const PERCENT_MULTIPLIER = 100;

/**
 * Доля от целого в процентах - для шкал прогресса.
 * Нулевое целое не ошибка: шкала в этом случае просто пуста.
 */
export function toPercent(value: number, total: number): number {
  return total === 0 ? 0 : (value / total) * PERCENT_MULTIPLIER;
}
