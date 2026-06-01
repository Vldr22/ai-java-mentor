package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String identifier;

    private ResourceNotFoundException(String message, String identifier) {
        super(message);
        this.identifier = identifier;
    }

    public static ResourceNotFoundException questionById(String id) {
        return new ResourceNotFoundException(
                String.format("%s%s", ErrorMessages.QUESTION_NOT_FOUND, id),
                id
        );
    }

    public static ResourceNotFoundException sessionById(String id) {
        return new ResourceNotFoundException(
                String.format("%s%s", ErrorMessages.SESSION_NOT_FOUND, id),
                id
        );
    }

    public static ResourceNotFoundException topicStatsByName(String topicName) {
        return new ResourceNotFoundException(
                String.format("%s%s", ErrorMessages.TOPIC_STATS_NOT_FOUND, topicName),
                topicName
        );
    }

    public static ResourceNotFoundException promptByName(String name) {
        return new ResourceNotFoundException(
                String.format("%s%s", ErrorMessages.PROMPT_NOT_FOUND, name),
                name
        );
    }

    public static ResourceNotFoundException promptLoadFailed(String path) {
        return new ResourceNotFoundException(
                String.format("%s%s", ErrorMessages.PROMPT_LOAD_FAILED, path),
                path
        );
    }

}
