package com.aijavamentor.repository;

import com.aijavamentor.domain.Session;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface SessionRepository extends MongoRepository<Session, String> {

}
