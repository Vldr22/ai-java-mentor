package com.aijavamentor.constants;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import lombok.experimental.UtilityClass;

/**
 * Сборка Redis-ключей. Описывает схему хранения для кэширования.
 */
@UtilityClass
public class CacheKeys {

    private final String QUESTION = "question:%s";
    private final String RANKING = "questions:%s:%s";
    private final String RANKING_REBUILD = "questions:%s:%s:rebuild:%s";
    private final String GENERATION_LOCK = "lock:generation:%s:%s";
    private final String RATE_LIMIT_IP = "ratelimit:ip:%s";
    private final String RATE_LIMIT_LOGIN = "ratelimit:ip:login:%s";
    private final String TOKEN_REVOCATION = "jwt:revoked:%s";

    public String question(String questionId) {
        return String.format(QUESTION, questionId);
    }

    public String ranking(String topicName, ContentType contentType) {
        return String.format(RANKING, topicName, contentType.name());
    }

    public String rankingRebuild(String topicName, ContentType contentType, String rebuildId) {
        return String.format(RANKING_REBUILD, topicName, contentType.name(), rebuildId);
    }

    public String generationLock(TopicName topicName, ContentType contentType) {
        return String.format(GENERATION_LOCK, topicName.name(), contentType.name());
    }

    public String rateLimitIp(String ip) {
        return String.format(RATE_LIMIT_IP, ip);
    }

    public String rateLimitLogin(String ip) {
        return String.format(RATE_LIMIT_LOGIN, ip);
    }

    public String tokenRevocation(String ownerId) {
        return String.format(TOKEN_REVOCATION, ownerId);
    }
}