package com.aijavamentor.repository;

import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TopicStatsRepository extends MongoRepository<TopicStats, String> {

    List<TopicStats> findAllByOwnerIdAndContentType(String ownerId, ContentType contentType);

    Optional<TopicStats> findByOwnerIdAndTopicNameAndContentType(String ownerId, TopicName topicName, ContentType contentType);

    void deleteByOwnerIdAndContentType(String ownerId, ContentType contentType);

}
