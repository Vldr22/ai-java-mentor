package com.aijavamentor.repository;

import com.aijavamentor.domain.AiUsageDaily;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AiUsageRepository extends MongoRepository<AiUsageDaily, String> {

    List<AiUsageDaily> findByIdGreaterThanEqualAndIdLessThanEqual(String startId, String endId, Sort sort);

}
