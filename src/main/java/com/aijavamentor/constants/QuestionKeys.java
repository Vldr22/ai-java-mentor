package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Имена полей документа Question в Mongo.
 */
@UtilityClass
public class QuestionKeys {

    public final String ID = "_id";
    public final String TOPIC_NAME = "topicName";
    public final String CONTENT_TYPE = "contentType";
    public final String CONTENT = "content";
    public final String USED_COUNT = "usedCount";
    public final String LAST_USED_AT = "lastUsedAt";
    public final String BEST_SCORE = "bestScore";
    public final String BEST_ANSWER = "bestAnswer";
    public final String CREATED_AT = "createdAt";

}