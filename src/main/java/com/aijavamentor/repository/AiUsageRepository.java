package com.aijavamentor.repository;

import com.aijavamentor.domain.AiUsageDaily;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AiUsageRepository extends MongoRepository<AiUsageDaily, String> {
}
