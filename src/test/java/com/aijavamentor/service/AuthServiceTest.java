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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - аутентификация по ключу")
class AuthServiceTest {

    private static final String ADMIN_KEY = "admin-root-key";
    private static final String USER_KEY = "user-access-key";
    private static final String TOKEN = "jwt-token";

    @Mock
    private SecurityProperties securityProperties;

    @Mock
    private AccessKeyRepository accessKeyRepository;

    @Mock
    private JwtTokenService jwtTokenService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("login - выдаёт ADMIN-токен когда ключ совпал с рут-ключом")
    void login_shouldReturnAdminToken_whenAdminKey() {
        // given
        when(securityProperties.adminKey()).thenReturn(ADMIN_KEY);
        when(jwtTokenService.generateToken(OwnerConstants.ADMIN, UserRole.ADMIN)).thenReturn(TOKEN);

        // when
        LoginResult result = authService.login(ADMIN_KEY);

        // then
        assertThat(result.role()).isEqualTo(UserRole.ADMIN);
        assertThat(result.token()).isEqualTo(TOKEN);
    }

    @Test
    @DisplayName("login - выдаёт USER-токен когда ключ активен в БД")
    void login_shouldReturnUserToken_whenActiveKey() {
        // given
        AccessKey accessKey = AccessKey.builder().id("owner-1").status(AccessKeyStatus.ACTIVE).build();
        when(securityProperties.adminKey()).thenReturn(ADMIN_KEY);
        when(accessKeyRepository.findByKeyHash(anyString())).thenReturn(Optional.of(accessKey));
        when(jwtTokenService.generateToken("owner-1", UserRole.USER)).thenReturn(TOKEN);

        // when
        LoginResult result = authService.login(USER_KEY);

        // then
        assertThat(result.role()).isEqualTo(UserRole.USER);
        assertThat(result.token()).isEqualTo(TOKEN);
    }

    @Test
    @DisplayName("login - бросает InvalidCredentials когда ключ не найден")
    void login_shouldThrow_whenKeyNotFound() {
        // given
        when(securityProperties.adminKey()).thenReturn(ADMIN_KEY);
        when(accessKeyRepository.findByKeyHash(anyString())).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> authService.login(USER_KEY))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(jwtTokenService);
    }

    @Test
    @DisplayName("login - бросает InvalidCredentials когда ключ найден, но не активен")
    void login_shouldThrow_whenKeyInactive() {
        // given
        AccessKey inactiveKey = AccessKey.builder().id("owner-1").status(AccessKeyStatus.INACTIVE).build();
        when(securityProperties.adminKey()).thenReturn(ADMIN_KEY);
        when(accessKeyRepository.findByKeyHash(anyString())).thenReturn(Optional.of(inactiveKey));

        // when & then
        assertThatThrownBy(() -> authService.login(USER_KEY))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(jwtTokenService);
    }
}
