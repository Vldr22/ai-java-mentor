package com.aijavamentor.repository;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuestionRepository extends MongoRepository<Question, String> {

    List<Question> findByTopicNameAndContentType(TopicName topicName, ContentType contentType);

    Page<Question> findByTopicNameAndContentType(TopicName topicName, ContentType contentType, Pageable pageable);

    int countByTopicNameAndContentType(TopicName topicName, ContentType contentType);

    void deleteByTopicNameAndContentType(TopicName topicName, ContentType contentType);

}