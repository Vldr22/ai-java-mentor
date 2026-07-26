package com.aijavamentor.client.resilience;

import org.springframework.beans.factory.annotation.Qualifier;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Квалификатор реального клиента провайдера - делегата, который оборачивает {@link ResilientAiClient}.
 * Различает его и обёртку без строкового qualifier.
 */
@Qualifier
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface DelegateAiClient {
}
