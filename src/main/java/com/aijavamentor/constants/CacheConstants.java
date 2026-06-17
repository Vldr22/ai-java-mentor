package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Redis ключи. Схема:
 *   question:{id} — RBucket, полный объект вопроса
 *   questions:{topicName}:{contentType} — RScoredSortedSet, ранжирование по usedCount
 */
@UtilityClass
public class CacheConstants {

    public final String QUESTION_CACHE_KEY = "question:";
    public final String QUESTION_RANKING_KEY = "questions:";

}
