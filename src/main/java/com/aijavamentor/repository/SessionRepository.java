package com.aijavamentor.repository;

import com.aijavamentor.domain.Session;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SessionRepository extends MongoRepository<Session, String> {

    List<Session> findByTopicName(String topicName);

}
