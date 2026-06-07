import hljs from 'highlight.js/lib/core';
import java from 'highlight.js/lib/languages/java';
import sql from 'highlight.js/lib/languages/sql';
import xml from 'highlight.js/lib/languages/xml';

hljs.registerLanguage('java', java);
hljs.registerLanguage('sql', sql);
hljs.registerLanguage('xml', xml);

export function highlightCode(code: string, language: string): string {
  const lang = hljs.getLanguage(language) ? language : 'java';
  return hljs.highlight(code, { language: lang }).value;
}
