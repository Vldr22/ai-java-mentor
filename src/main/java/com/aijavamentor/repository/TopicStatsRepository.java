package com.aijavamentor.repository;

import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.ContentType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TopicStatsRepository extends MongoRepository<TopicStats, String> {

    List<TopicStats> findAllByContentType(ContentType contentType);

    Optional<TopicStats> findByTopicNameAndContentType(String topicName, ContentType contentType);

}
