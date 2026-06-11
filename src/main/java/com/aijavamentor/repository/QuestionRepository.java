package com.aijavamentor.repository;

import com.aijavamentor.domain.Question;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuestionRepository extends MongoRepository<Question, String> {

    List<Question> findByTopicName(String topicName);

    int countByTopicName(String topicName);

    void deleteByTopicName(String topicName);

}