package com.aijavamentor.security;

import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.properties.SecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtTokenService - выпуск и проверка JWT")
class JwtTokenServiceTest {

    private static final String SECRET = "WdGmVN0G+KV7ML+ER45bTCgUmL+A9+FdghVZ73agQU2iHdQDalGdraun624Q7NkD";
    private static final String OTHER_SECRET = "1KvjcyK+mvPns+Z2o5IcGOL1HezpTGUMh4XDVy67n2OO3p14LKpLyNGuHXD9mmjB";
    private static final String WEAK_SECRET = "o10f3kdLXqejWuXNpKyOSQ==";
    private static final Duration TTL = Duration.ofHours(1);
    private static final String OWNER_ID = "owner-1";

    private JwtTokenService serviceWith(String secret, Duration ttl) {
        SecurityProperties properties = new SecurityProperties(
                "admin-key", new SecurityProperties.Jwt(secret, ttl), false);
        return new JwtTokenService(properties);
    }

    @Test
    @DisplayName("generateToken + verifyToken - round-trip восстанавливает ownerId и роль")
    void verifyToken_shouldRestoreOwnerAndRole_whenTokenValid() {
        // given
        JwtTokenService service = serviceWith(SECRET, TTL);
        String token = service.generateToken(OWNER_ID, UserRole.USER);

        // when
        Optional<Claims> claims = service.verifyToken(token);

        // then
        assertThat(claims).isPresent();
        assertThat(service.extractUser(claims.get()).ownerId()).isEqualTo(OWNER_ID);
        assertThat(service.extractUser(claims.get()).role()).isEqualTo(UserRole.USER);
    }

    @Test
    @DisplayName("verifyToken - отвергает подделанный токен")
    void verifyToken_shouldReturnEmpty_whenTampered() {
        // given
        JwtTokenService service = serviceWith(SECRET, TTL);
        String tampered = service.generateToken(OWNER_ID, UserRole.USER) + "tampered";

        // when & then
        assertThat(service.verifyToken(tampered)).isEmpty();
    }

    @Test
    @DisplayName("verifyToken - отвергает токен, подписанный другим ключом")
    void verifyToken_shouldReturnEmpty_whenSignedWithOtherKey() {
        // given
        String foreignToken = serviceWith(OTHER_SECRET, TTL).generateToken(OWNER_ID, UserRole.USER);
        JwtTokenService service = serviceWith(SECRET, TTL);

        // when & then
        assertThat(service.verifyToken(foreignToken)).isEmpty();
    }

    @Test
    @DisplayName("verifyToken - отвергает истёкший токен")
    void verifyToken_shouldReturnEmpty_whenExpired() {
        // given
        JwtTokenService service = serviceWith(SECRET, Duration.ofSeconds(-1));
        String token = service.generateToken(OWNER_ID, UserRole.USER);

        // when & then
        assertThat(service.verifyToken(token)).isEmpty();
    }

    @Test
    @DisplayName("verifyToken - отвергает мусор вместо токена")
    void verifyToken_shouldReturnEmpty_whenGarbage() {
        // given
        JwtTokenService service = serviceWith(SECRET, TTL);

        // when & then
        assertThat(service.verifyToken("not.a.valid.jwt")).isEmpty();
    }

    @Test
    @DisplayName("renew - выдаёт новый токен когда до конца срока осталось меньше половины")
    void renew_shouldReturnToken_whenLessThanHalfLeft() {
        // given - токен выпущен на 10 минут, проверяет его сервис со сроком в час
        JwtTokenService shortLived = serviceWith(SECRET, Duration.ofMinutes(10));
        JwtTokenService service = serviceWith(SECRET, TTL);
        Claims claims = service.verifyToken(shortLived.generateToken(OWNER_ID, UserRole.USER)).orElseThrow();

        // when
        Optional<String> renewed = service.renew(claims);

        // then
        assertThat(renewed).isPresent();
        assertThat(service.extractUser(service.verifyToken(renewed.get()).orElseThrow()).ownerId())
                .isEqualTo(OWNER_ID);
    }

    @Test
    @DisplayName("renew - ничего не выдаёт для только что выпущенного токена")
    void renew_shouldReturnEmpty_whenTokenFresh() {
        // given
        JwtTokenService service = serviceWith(SECRET, TTL);
        Claims claims = service.verifyToken(service.generateToken(OWNER_ID, UserRole.USER)).orElseThrow();

        // when & then
        assertThat(service.renew(claims)).isEmpty();
    }

    @Test
    @DisplayName("конструктор - бросает WeakKeyException когда ключ короче 32 байт")
    void constructor_shouldThrow_whenKeyTooShort() {
        // when & then
        assertThatThrownBy(() -> serviceWith(WEAK_SECRET, TTL))
                .isInstanceOf(WeakKeyException.class);
    }

    @Test
    @DisplayName("конструктор - бросает SecurityException когда секрет не Base64")
    void constructor_shouldThrow_whenSecretNotBase64() {
        // when & then
        assertThatThrownBy(() -> serviceWith("@@@not-base64@@@", TTL))
                .isInstanceOf(SecurityException.class);
    }


}
