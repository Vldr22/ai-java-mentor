import { ContentType } from '@enums/content-type';

/**
 * Формы существительного для склонения по числу.
 */
export interface PluralForms {
  one: string;
  few: string;
  many: string;
}

/**
 * Как называется единица работы в зависимости от типа контента:
 * в теории отвечают на вопросы, в код-ревью разбирают задачи.
 */
export const CONTENT_TYPE_UNITS: Record<ContentType, PluralForms> = {
  [ContentType.THEORY]: {
    one: 'вопрос',
    few: 'вопроса',
    many: 'вопросов'
  },
  [ContentType.CODE_REVIEW]: {
    one: 'задача',
    few: 'задачи',
    many: 'задач'
  },
};

export const TOPIC_UNITS: PluralForms = {
  one: 'тема',
  few: 'темы',
  many: 'тем'
};

export const SESSION_UNITS: PluralForms = {
  one: 'сессия',
  few: 'сессии',
  many: 'сессий'
};

export const QUESTION_UNITS: PluralForms = {
  one: 'вопрос',
  few: 'вопроса',
  many: 'вопросов'
};
