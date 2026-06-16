export function getScoreClass(score: number): string {
  if (score >= 8) return 'score--high';
  if (score >= 5) return 'score--mid';
  return 'score--low';
}

export function getScoreWidth(score: number): string {
  return `${(score / 10) * 100}%`;
}
