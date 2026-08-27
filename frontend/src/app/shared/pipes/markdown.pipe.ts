import { Pipe, PipeTransform } from '@angular/core';
import { Marked } from 'marked';
import { markedHighlight } from 'marked-highlight';
import { highlightCode } from '@shared/utils/highlight.utils';

const CODE_CLASS_PREFIX = 'hljs language-';

const marked = new Marked(
  markedHighlight({
    langPrefix: CODE_CLASS_PREFIX,
    highlight: (code: string, language: string) => highlightCode(code, language),
  }),
);

/**
 * Превращает разметку markdown в HTML: так приходят и оценка модели, и эталонные ответы.
 * Блоки кода внутри сразу подсвечиваются.
 */
@Pipe({
  name: 'markdown',
})
export class MarkdownPipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    if (!value) {
      return '';
    }

    return marked.parse(value, { async: false }) as string;
  }
}
