import hljs from 'highlight.js/lib/core';
import java from 'highlight.js/lib/languages/java';
import sql from 'highlight.js/lib/languages/sql';
import xml from 'highlight.js/lib/languages/xml';
import json from 'highlight.js/lib/languages/json';
import bash from 'highlight.js/lib/languages/bash';
import yaml from 'highlight.js/lib/languages/yaml';
import properties from 'highlight.js/lib/languages/properties';

/** Язык по умолчанию: приложение о Java, и код почти всегда на ней. */
export const DEFAULT_CODE_LANGUAGE = 'java';

hljs.registerLanguage('java', java);
hljs.registerLanguage('sql', sql);
hljs.registerLanguage('xml', xml);
hljs.registerLanguage('json', json);
hljs.registerLanguage('bash', bash);
hljs.registerLanguage('yaml', yaml);
hljs.registerLanguage('properties', properties);

/**
 * Подсвечивает код. Незнакомый язык не ошибка - модель может назвать его как угодно,
 * поэтому в таком случае разбираем как Java.
 */
export function highlightCode(code: string, language: string): string {
  const known = hljs.getLanguage(language) ? language : DEFAULT_CODE_LANGUAGE;

  return hljs.highlight(code, { language: known }).value;
}
