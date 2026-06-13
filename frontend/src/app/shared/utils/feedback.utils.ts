import { AiFeedbackResponse } from '@core/models/models';

/**
 * Парсит потоковый ответ AI в объект фидбека.
 * Убирает markdown-обёртку ```json ... ``` и разбирает JSON.
 * Возвращает null, если текст ещё неполный или не является валидным JSON.
 */
export function parseAiFeedback(text: string): AiFeedbackResponse | null {
  if (!text) {
    return null;
  }
  try {
    const cleaned = text
      .replace(/```json\s*/g, '')
      .replace(/```\s*$/g, '')
      .trim();
    return JSON.parse(cleaned) as AiFeedbackResponse;
  } catch {
    return null;
  }
}
