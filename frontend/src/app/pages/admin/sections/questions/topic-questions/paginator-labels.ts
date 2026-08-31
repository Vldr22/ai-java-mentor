import { Provider } from '@angular/core';
import { MatPaginatorIntl } from '@angular/material/paginator';

/**
 * Подписи пагинатора. Material подписывает его по-английски, а интерфейс русский.
 */
const PAGINATOR_LABELS = {
  ITEMS_PER_PAGE: 'Вопросов на странице:',
  NEXT_PAGE: 'Следующая страница',
  PREVIOUS_PAGE: 'Предыдущая страница',
  FIRST_PAGE: 'Первая страница',
  LAST_PAGE: 'Последняя страница',
  OF: 'из',
} as const;

/**
 * Диапазон вида «1 - 20 из 74». Пустой список подписи не получает:
 * о нём уже сказано отдельным сообщением.
 */
function rangeLabel(page: number, pageSize: number, length: number): string {
  if (length === 0) {
    return '';
  }

  const start = page * pageSize + 1;
  const end = Math.min(start + pageSize - 1, length);

  return `${start} - ${end} ${PAGINATOR_LABELS.OF} ${length}`;
}

export function providePaginatorLabels(): Provider {
  return {
    provide: MatPaginatorIntl,
    useFactory: (): MatPaginatorIntl => {
      const intl = new MatPaginatorIntl();

      intl.itemsPerPageLabel = PAGINATOR_LABELS.ITEMS_PER_PAGE;
      intl.nextPageLabel = PAGINATOR_LABELS.NEXT_PAGE;
      intl.previousPageLabel = PAGINATOR_LABELS.PREVIOUS_PAGE;
      intl.firstPageLabel = PAGINATOR_LABELS.FIRST_PAGE;
      intl.lastPageLabel = PAGINATOR_LABELS.LAST_PAGE;
      intl.getRangeLabel = rangeLabel;

      return intl;
    },
  };
}
