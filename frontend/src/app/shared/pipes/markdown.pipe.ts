import { Pipe, PipeTransform } from '@angular/core';
import { Marked } from 'marked';
import { markedHighlight } from 'marked-highlight';
import { highlightCode } from '@shared/utils/highlight.utils';
import { enrichInlineCode } from '@shared/utils/markup.utils';

const marked = new Marked(
  markedHighlight({
    langPrefix: 'hljs language-',
    highlight: (code: string, language: string) => highlightCode(code, language)
  })
);

@Pipe({
  name: 'markdown'
})
export class MarkdownPipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    if (!value) return '';
    return marked.parse(enrichInlineCode(value), { async: false }) as string;
  }
}
