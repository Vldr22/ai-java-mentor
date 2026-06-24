package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.AccessKeyStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Ключ доступа = удостоверение USER-владельца. Сам ключ в БД не хранится,
 * только его SHA-256 хэш. {@code id} документа служит ownerId для данных владельца.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "access_keys")
public class AccessKey {

    @Id
    private String id;

    @Indexed(unique = true)
    private String keyHash;

    private String description;

    private AccessKeyStatus status;

    private LocalDateTime createdAt;

}