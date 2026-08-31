package com.aijavamentor.validation;

import com.aijavamentor.constants.ErrorMessages;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Требует лимит теории для каждой темы: тема без записи оказалась бы недоступной незаметно.
 */
@Documented
@Constraint(validatedBy = AllTopicsConfiguredValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AllTopicsConfigured {

    String message() default ErrorMessages.THEORY_LIMITS_INCOMPLETE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}