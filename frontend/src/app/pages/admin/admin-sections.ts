import { AdminRoute } from '@config/routes';

/**
 * Раздел панели: адрес, подпись вкладки и иконка.
 */
export interface AdminSection {
  path: AdminRoute;
  label: string;
  icon: string;
}

/**
 * Разделы в порядке вкладок. Тип требует запись для каждого значения перечисления:
 * добавленный раздел не соберётся, пока ему не задали подпись и иконку.
 */
const SECTIONS: Record<AdminRoute, Omit<AdminSection, 'path'>> = {
  [AdminRoute.USAGE]: {
    label: 'Расход',
    icon: 'payments',
  },
  [AdminRoute.KEYS]: {
    label: 'Ключи доступа',
    icon: 'key',
  },
  [AdminRoute.QUESTIONS]: {
    label: 'Пул вопросов',
    icon: 'quiz',
  },
};

export const ADMIN_SECTIONS: AdminSection[] = Object.entries(SECTIONS).map(
  ([path, section]) => ({ path: path as AdminRoute, ...section }),
);
