export function getScoreColor(_score: number): string {
  return 'var(--text)';
}

export function getScoreWidth(score: number): string {
  return `${(score / 10) * 100}%`;
}
