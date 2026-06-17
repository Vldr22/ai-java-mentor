package com.aijavamentor.validation;

import com.aijavamentor.properties.ValidationProperties;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

/**
 * Проверяет, что длина ответа не превышает лимит из {@link ValidationProperties}.
 * {@code null} пропускает — за пустоту отвечает {@code @NotBlank}.
 */
@RequiredArgsConstructor
public class AnswerLengthValidator implements ConstraintValidator<AnswerLength, String> {

    private final ValidationProperties validationProperties;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return value.length() <= validationProperties.maxAnswerLength();
    }
}
