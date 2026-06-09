package com.aijavamentor.repository;

import com.aijavamentor.domain.Question;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends MongoRepository<Question, String> {

    List<Question> findByTopicName(String topicName);

    Optional<Question> findById(String id);

    long countByTopicName(String topicName);

}
