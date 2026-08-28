package com.aijavamentor.security;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.properties.SecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/**
 * Выпуск и проверка JWT с ownerId и ролью.
 */
@Slf4j
@Service
public class JwtTokenService {

    private final SecretKey signingKey;

    private final SecurityProperties securityProperties;

    public JwtTokenService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
        byte[] keyBytes = decodeSecret(securityProperties.jwt().secret());

        if (keyBytes.length < SecurityConstants.MIN_KEY_BYTES) {
            throw new WeakKeyException(ErrorMessages.WEAK_KEY_MESSAGE);
        }

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String ownerId, UserRole role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(ownerId)
                .claim(SecurityConstants.ROLE_CLAIM, role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(securityProperties.jwt().ttl())))
                .signWith(signingKey)
                .compact();
    }

    public Optional<Claims> verifyToken(String token) {
        try {
            return Optional.of(extractClaims(token));
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token validation failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<String> renew(Claims claims) {
        if (!isRenewalNeeded(claims)) {
            return Optional.empty();
        }

        AuthenticatedUser user = extractUser(claims);

        return Optional.of(generateToken(user.ownerId(), user.role()));
    }

    public AuthenticatedUser extractUser(Claims claims) {
        return new AuthenticatedUser(
                claims.getSubject(),
                UserRole.valueOf(claims.get(SecurityConstants.ROLE_CLAIM, String.class)));
    }

    private boolean isRenewalNeeded(Claims claims) {
        Duration remaining = Duration.between(Instant.now(), claims.getExpiration().toInstant());

        return remaining.compareTo(halfTtl()) < 0;
    }

    private Duration halfTtl() {
        return securityProperties.jwt().ttl().dividedBy(2);
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private byte[] decodeSecret(String secret) {
        try {
            return Decoders.BASE64.decode(secret);
        } catch (Exception e) {
            throw new SecurityException(ErrorMessages.INVALID_SECRET_KEY, e);
        }
    }

}