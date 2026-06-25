package com.aijavamentor.service;

import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.domain.AccessKey;
import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.LoginResult;
import com.aijavamentor.exception.InvalidCredentialsException;
import com.aijavamentor.properties.SecurityProperties;
import com.aijavamentor.repository.AccessKeyRepository;
import com.aijavamentor.security.JwtTokenService;
import com.aijavamentor.security.KeyHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Аутентификация по ключу: рут-ключ из конфига — ADMIN, активный ключ из БД — USER,
 * иначе ключ невалиден. Возвращает подписанный JWT.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SecurityProperties securityProperties;
    private final AccessKeyRepository accessKeyRepository;
    private final JwtTokenService jwtTokenService;

    public LoginResult login(String rawKey) {
        if (isAdminKey(rawKey)) {
            return createToken(OwnerConstants.ADMIN, UserRole.ADMIN);
        }

        AccessKey accessKey = accessKeyRepository.findByKeyHash(KeyHasher.hash(rawKey))
                .filter(key -> key.getStatus() == AccessKeyStatus.ACTIVE)
                .orElseThrow(InvalidCredentialsException::invalidKey);
        return createToken(accessKey.getId(), UserRole.USER);
    }

    private LoginResult createToken(String ownerId, UserRole role) {
        return new LoginResult(jwtTokenService.generateToken(ownerId, role), role);
    }

    private boolean isAdminKey(String rawKey) {
        return MessageDigest.isEqual(
                rawKey.getBytes(StandardCharsets.UTF_8),
                securityProperties.adminKey().getBytes(StandardCharsets.UTF_8));
    }
}