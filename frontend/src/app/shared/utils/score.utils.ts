export function getScoreColor(score: number): string {
  if (score >= 8) return 'var(--success)';
  if (score >= 5) return 'var(--warning)';
  return 'var(--error)';
}

export function getScoreWidth(score: number): string {
  return `${(score / 10) * 100}%`;
}
