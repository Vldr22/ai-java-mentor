package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import lombok.Getter;

@Getter
public class AiServiceException extends RuntimeException {

    private final String provider;

    private AiServiceException(String message, String provider) {
        super(message);
        this.provider = provider;
    }

    public static AiServiceException callFailed(String provider) {
        return new AiServiceException(
                String.format("%s%s", ErrorMessages.AI_SERVICE_CALL_FAILED, provider),
                provider
        );
    }

    public static AiServiceException streamFailed(String provider) {
        return new AiServiceException(
                String.format("%s%s", ErrorMessages.AI_STREAM_FAILED, provider),
                provider
        );
    }

    public static AiServiceException unknownProvider(String provider) {
        return new AiServiceException(
                String.format("%s%s", ErrorMessages.AI_UNKNOWN_PROVIDER, provider),
                provider
        );
    }

}
