package com.aijavamentor.repository;

import com.aijavamentor.domain.TopicStats;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TopicStatsRepository extends MongoRepository<TopicStats, String> {

    Optional<TopicStats> findByTopicName(String topicName);

}
