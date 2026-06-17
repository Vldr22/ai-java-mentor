package com.aijavamentor.repository;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuestionRepository extends MongoRepository<Question, String> {

    List<Question> findByTopicNameAndContentType(String topicName, ContentType contentType);

    int countByTopicNameAndContentType(String topicName, ContentType contentType);

    void deleteByTopicName(String topicName);

}