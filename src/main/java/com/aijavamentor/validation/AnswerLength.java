package com.aijavamentor.validation;

import com.aijavamentor.constants.ValidationMessages;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Ограничивает длину текстового ответа лимитом из {@code app.validation.max-answer-length}.
 * Защита от раздувания input-токенов при оценке ответа AI.
 */
@Documented
@Constraint(validatedBy = AnswerLengthValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface AnswerLength {

    String message() default ValidationMessages.ANSWER_TOO_LONG;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
