package com.aijavamentor;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * Базовый класс интеграционных тестов: поднимает контекст на профиле {@code test}
 * с контейнерами MongoDB и Redis. Наследники получают готовое окружение.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public abstract class BaseIntegrationTest {
}
