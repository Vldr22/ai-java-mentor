package com.aijavamentor.repository;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AnswerRepository extends MongoRepository<Answer, String> {

    List<Answer> findBySessionId(String sessionId);

    long countByOwnerIdAndMode(String ownerId, LearningMode mode);

}
