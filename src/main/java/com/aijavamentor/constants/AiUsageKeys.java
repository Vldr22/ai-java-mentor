package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Имена полей документа AiUsageDaily в Mongo.
 */
@UtilityClass
public class AiUsageKeys {

    public final String ID = "_id";
    public final String INPUT_TOKENS = "inputTokens";
    public final String OUTPUT_TOKENS = "outputTokens";
    public final String CACHE_CREATION_TOKENS = "cacheCreationTokens";
    public final String CACHE_READ_TOKENS = "cacheReadTokens";
    public final String COST_CENTS = "costCents";
    public final String REQUEST_COUNT = "requestCount";
    public final String UPDATED_AT = "updatedAt";

}
