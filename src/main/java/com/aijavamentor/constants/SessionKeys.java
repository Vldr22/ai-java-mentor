package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Имена полей документа Session в Mongo.
 */
@UtilityClass
public class SessionKeys {

    public final String ID = "_id";
    public final String OWNER_ID = "ownerId";
    public final String STATUS = "status";
    public final String PROCESSING_ID = "processingId";
    public final String PROCESSING_STARTED_AT = "processingStartedAt";
    public final String TOTAL_QUESTIONS = "totalQuestions";
    public final String QUESTION_IDS = "questionIds";
    public final String QUESTION_ID_AT_INDEX = QUESTION_IDS + ".%d";
    public final String AVERAGE_SCORE = "averageScore";
    public final String FINISHED_AT = "finishedAt";

}
