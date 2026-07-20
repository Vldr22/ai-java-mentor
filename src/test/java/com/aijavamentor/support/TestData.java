package com.aijavamentor.support;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import net.datafaker.Faker;

/**
 * Object Mother доменных объектов для тестов: билдеры с дефолтами, id уникальны.
 */
public final class TestData {

    private static final Faker FAKER = new Faker();

    private TestData() {
    }

    public static Question.QuestionBuilder question() {
        return Question.builder()
                .id(FAKER.internet().uuid())
                .topicName(TopicName.OOP)
                .contentType(ContentType.THEORY);
    }

    public static Session.SessionBuilder session() {
        return Session.builder()
                .id(FAKER.internet().uuid())
                .ownerId(FAKER.internet().uuid());
    }
}
