const CODE_SEGMENT = /(```[\s\S]*?```|`[^`]*`)/g;
const ANNOTATION = /(^|[^\w`@])(@[A-Za-z]\w*)/g;
const QUOTED_TOKEN = /"([A-Za-z_][\w.]*(?:\([^")]*\))?)"/g;

export function enrichInlineCode(text: string): string {
  return text
    .split(CODE_SEGMENT)
    .map(segment => (segment.startsWith('`') ? segment : enrichProse(segment)))
    .join('');
}

function enrichProse(prose: string): string {
  return prose
    .replace(ANNOTATION, (_match, prefix, annotation) => `${prefix}\`${annotation}\``)
    .replace(QUOTED_TOKEN, (_match, token) => `\`${token}\``);
}
