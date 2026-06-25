package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Имена полей документа TopicStats в Mongo.
 */
@UtilityClass
public class TopicStatsKeys {

    public final String OWNER_ID = "ownerId";
    public final String TOPIC_NAME = "topicName";
    public final String CONTENT_TYPE = "contentType";
    public final String TOTAL_SESSIONS = "totalSessions";
    public final String TOTAL_QUESTIONS = "totalQuestions";
    public final String TOTAL_SCORE = "totalScore";
    public final String LAST_PRACTICED_AT = "lastPracticedAt";

}