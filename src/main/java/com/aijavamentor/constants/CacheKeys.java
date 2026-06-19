package com.aijavamentor.constants;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import lombok.experimental.UtilityClass;

/**
 * Сборка Redis-ключей. Описывает схему хранения для кэширования
 */
@UtilityClass
public class CacheKeys {

    private final String QUESTION_PREFIX = "question:";
    private final String RANKING_PREFIX = "questions:";
    private final String GENERATION_LOCK_PREFIX = "lock:generation:";
    private final String SEPARATOR = ":";

    public String question(String questionId) {
        return QUESTION_PREFIX + questionId;
    }

    public String ranking(String topicName, ContentType contentType) {
        return RANKING_PREFIX + topicName + SEPARATOR + contentType.name();
    }

    public String generationLock(TopicName topicName, ContentType contentType) {
        return GENERATION_LOCK_PREFIX + topicName.name() + SEPARATOR + contentType.name();
    }
}
