package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Имена полей документа Session в Mongo.
 */
@UtilityClass
public class SessionKeys {

    public final String ID = "_id";
    public final String TOTAL_QUESTIONS = "totalQuestions";
    public final String QUESTION_IDS = "questionIds";
    public final String AVERAGE_SCORE = "averageScore";
    public final String FINISHED_AT = "finishedAt";

}