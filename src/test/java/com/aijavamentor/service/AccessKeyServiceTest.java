package com.aijavamentor.service;

import com.aijavamentor.domain.AccessKey;
import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.dto.internal.CreatedAccessKey;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.repository.AccessKeyRepository;
import com.aijavamentor.security.TokenBlacklistService;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccessKeyService - управление ключами доступа")
class AccessKeyServiceTest {

    private static final Faker FAKER = new Faker();

    @Mock
    private AccessKeyRepository accessKeyRepository;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private AccessKeyService accessKeyService;

    private String accessKeyId;

    @BeforeEach
    void setUp() {
        accessKeyId = FAKER.internet().uuid();
    }

    @Test
    @DisplayName("create - сохраняет ключ и возвращает сырой ключ вместе с сущностью")
    void create_shouldSaveKeyAndReturnRawKey() {
        // given
        when(accessKeyRepository.save(any(AccessKey.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        CreatedAccessKey created = accessKeyService.create("Тестовый ключ");

        // then
        assertThat(created.rawKey()).isNotBlank();
        assertThat(created.accessKey().getStatus()).isEqualTo(AccessKeyStatus.ACTIVE);
        assertThat(created.accessKey().getDescription()).isEqualTo("Тестовый ключ");
    }

    @Test
    @DisplayName("updateStatus - бросает NotFound когда ключа с таким id нет")
    void updateStatus_shouldThrowNotFound_whenKeyMissing() {
        // given
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(AccessKey.class))).thenReturn(null);

        // when & then
        assertThatThrownBy(() -> accessKeyService.updateStatus(accessKeyId, AccessKeyStatus.INACTIVE))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(tokenBlacklistService);
    }

    @Test
    @DisplayName("updateStatus - блэклистит владельца когда статус становится не ACTIVE")
    void updateStatus_shouldBlacklistOwner_whenStatusInactive() {
        // given
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(AccessKey.class)))
                .thenReturn(buildAccessKey(accessKeyId, AccessKeyStatus.INACTIVE));

        // when
        accessKeyService.updateStatus(accessKeyId, AccessKeyStatus.INACTIVE);

        // then
        verify(tokenBlacklistService).blacklist(accessKeyId);
    }

    @Test
    @DisplayName("updateStatus - снимает отзыв когда ключ возвращается в ACTIVE")
    void updateStatus_shouldClearBlacklist_whenStatusActive() {
        // given
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(AccessKey.class)))
                .thenReturn(buildAccessKey(accessKeyId, AccessKeyStatus.ACTIVE));

        // when
        accessKeyService.updateStatus(accessKeyId, AccessKeyStatus.ACTIVE);

        // then
        verify(tokenBlacklistService).clear(accessKeyId);
        verify(tokenBlacklistService, never()).blacklist(any());
    }

    private AccessKey buildAccessKey(String id, AccessKeyStatus status) {
        return AccessKey.builder()
                .id(id)
                .keyHash("хэш")
                .description("Тестовый ключ")
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
