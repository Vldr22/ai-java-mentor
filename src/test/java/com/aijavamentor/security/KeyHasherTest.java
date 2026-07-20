package com.aijavamentor.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("KeyHasher - SHA-256 хэширование ключей")
class KeyHasherTest {

    private static final String SHA256_OF_ABC =
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

    @Test
    @DisplayName("hash - совпадает с эталонным вектором SHA-256")
    void hash_shouldMatchKnownSha256Vector() {
        // when & then
        assertThat(KeyHasher.hash("abc")).isEqualTo(SHA256_OF_ABC);
    }

    @Test
    @DisplayName("hash - детерминирован: одинаковый вход даёт одинаковый хэш")
    void hash_shouldReturnSameHash_forSameInput() {
        // given
        String key = "ajm_secret-access-key";

        // when & then
        assertThat(KeyHasher.hash(key)).isEqualTo(KeyHasher.hash(key));
    }

    @Test
    @DisplayName("hash - разные ключи дают разные хэши")
    void hash_shouldReturnDifferentHash_forDifferentInput() {
        // when & then
        assertThat(KeyHasher.hash("key-one")).isNotEqualTo(KeyHasher.hash("key-two"));
    }
}
