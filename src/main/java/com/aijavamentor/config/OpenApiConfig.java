package com.aijavamentor.config;

import com.aijavamentor.constants.SecurityConstants;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Конфигурация OpenAPI: метаданные API и описание из swagger-description.md.
 */
@Configuration
public class OpenApiConfig {

    private static final String API_TITLE = "AIJavaMentor";
    private static final String API_VERSION = "1.0.0";
    private static final String CONTACT_NAME = "Vladimir - GitHub";
    private static final String CONTACT_URL = "https://github.com/Vldr22";
    private static final String DESCRIPTION_PATH = "/swagger-description.md";

    private static final String EXTERNAL_DOCS_DESCRIPTION = "Репозиторий проекта";
    private static final String EXTERNAL_DOCS_URL = "https://github.com/Vldr22/AIJavaMentor";

    private static final String LOCAL_SERVER_URL = "http://localhost:8080";
    private static final String LOCAL_SERVER_DESCRIPTION = "Локальный запуск";

    public static final String SECURITY_SCHEME_NAME = "Cookie Authentication";
    private static final String JWT_DESCRIPTION = "JWT в HttpOnly-cookie, выставляется через POST /api/v1/auth/login";

    public static final String TAG_AUTH = "Авторизация";
    public static final String TAG_CONFIG = "Конфигурация";
    public static final String TAG_SESSIONS = "Сессии";
    public static final String TAG_ANSWERS = "Ответы";
    public static final String TAG_TOPICS = "Темы";
    public static final String TAG_ADMIN_ACCESS_KEYS = "Админ: ключи доступа";
    public static final String TAG_ADMIN_QUESTIONS = "Админ: пул вопросов";
    public static final String TAG_ADMIN_USAGE = "Админ: расход на AI";
    public static final String TAG_ADMIN_OWNERS = "Админ: владельцы";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(API_TITLE)
                        .version(API_VERSION)
                        .description(loadDescription())
                        .contact(new Contact().name(CONTACT_NAME).url(CONTACT_URL)))
                .externalDocs(new ExternalDocumentation()
                        .description(EXTERNAL_DOCS_DESCRIPTION)
                        .url(EXTERNAL_DOCS_URL))
                // Прод-сервер добавить сюда вторым элементом после деплоя за nginx (эпик 7)
                .servers(List.of(
                        new Server().url(LOCAL_SERVER_URL).description(LOCAL_SERVER_DESCRIPTION)))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name(SecurityConstants.COOKIE_NAME)
                                .description(JWT_DESCRIPTION)))
                .tags(List.of(
                        new Tag().name(TAG_AUTH).description("Вход по ключу доступа и выход"),
                        new Tag().name(TAG_CONFIG).description("Клиентская конфигурация"),
                        new Tag().name(TAG_SESSIONS).description("Управление сессиями обучения"),
                        new Tag().name(TAG_ANSWERS).description("Управление ответами пользователя"),
                        new Tag().name(TAG_TOPICS).description("Статистика по темам обучения"),
                        new Tag().name(TAG_ADMIN_ACCESS_KEYS).description("Выдача и отзыв ключей доступа"),
                        new Tag().name(TAG_ADMIN_QUESTIONS).description("Просмотр, поиск и удаление вопросов пула"),
                        new Tag().name(TAG_ADMIN_USAGE).description("Отчёт о расходе на AI за день и период"),
                        new Tag().name(TAG_ADMIN_OWNERS).description("Список владельцев и их статистика по темам")
                ));
    }


    private String loadDescription() {
        InputStream input = getClass().getResourceAsStream(DESCRIPTION_PATH);
        if (input == null) {
            return API_TITLE;
        }
        try (input) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return API_TITLE;
        }
    }

}