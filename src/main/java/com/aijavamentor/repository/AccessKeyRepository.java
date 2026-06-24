package com.aijavamentor.repository;

import com.aijavamentor.domain.AccessKey;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AccessKeyRepository extends MongoRepository<AccessKey, String> {

    Optional<AccessKey> findByKeyHash(String keyHash);

}
