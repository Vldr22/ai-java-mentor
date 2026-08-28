package com.aijavamentor.service;

import com.aijavamentor.constants.AccessKeyKeys;
import com.aijavamentor.domain.AccessKey;
import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.dto.internal.CreatedAccessKey;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.repository.AccessKeyRepository;
import com.aijavamentor.security.AccessKeyGenerator;
import com.aijavamentor.security.KeyHasher;
import com.aijavamentor.security.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Управление ключами доступа: создание (хранится только хэш), список и смена статуса.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccessKeyService {

    private final AccessKeyRepository accessKeyRepository;
    private final TokenBlacklistService tokenBlacklistService;
    private final MongoTemplate mongoTemplate;

    public CreatedAccessKey create(String description) {
        String rawKey = AccessKeyGenerator.generate();
        AccessKey accessKey = accessKeyRepository.save(AccessKey.builder()
                .keyHash(KeyHasher.hash(rawKey))
                .description(description)
                .status(AccessKeyStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build());
        log.debug("Created access key: {}", accessKey.getId());
        return new CreatedAccessKey(rawKey, accessKey);
    }

    public List<AccessKey> findAll() {
        return accessKeyRepository.findAll();
    }

    public void updateStatus(String id, AccessKeyStatus status) {
        AccessKey updated = mongoTemplate.findAndModify(
                Query.query(Criteria.where(AccessKeyKeys.ID).is(id)),
                new Update().set(AccessKeyKeys.STATUS, status),
                AccessKey.class);

        if (updated == null) {
            throw ResourceNotFoundException.accessKeyById(id);
        }

        log.debug("Updated access key {} status to {}", id, status);

        if (status == AccessKeyStatus.ACTIVE) {
            tokenBlacklistService.clear(id);
            log.debug("Cleared blacklist for owner {} - key is active again", id);
        } else {
            tokenBlacklistService.blacklist(id);
            log.debug("Blacklisted owner {} - already issued JWT will be rejected immediately", id);
        }
    }
}
