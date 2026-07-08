package com.aijavamentor.repository;

import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SessionRepository extends MongoRepository<Session, String> {

    Optional<Session> findByIdAndOwnerId(String id, String ownerId);

    long countByOwnerIdAndMode(String ownerId, LearningMode mode);

}
