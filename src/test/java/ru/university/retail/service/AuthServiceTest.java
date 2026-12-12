package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import ru.university.retail.dto.LoginRequest;
import ru.university.retail.dto.LoginResponse;
import ru.university.retail.dto.UserLoggedDto;
import ru.university.retail.jwt.JwtTokenProviderImpl;
import ru.university.retail.model.Role;
import ru.university.retail.model.Token;
import ru.university.retail.model.TokenType;
import ru.university.retail.model.User;
import ru.university.retail.repository.TokenRepository;
import ru.university.retail.repository.UserRepository;
import ru.university.retail.util.CookieUtil;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenRepository tokenRepository;

    @Mock
    private JwtTokenProviderImpl tokenProvider;

    @Mock
    private CookieUtil cookieUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "accessTokenDurationMinute", 5L);
        ReflectionTestUtils.setField(authService, "accessTokenDurationSecond", 300L);
        ReflectionTestUtils.setField(authService, "refreshTokenDurationDay", 7L);
        ReflectionTestUtils.setField(authService, "refreshTokenDurationSecond", 604800L);

        Role adminRole = Role.builder().id(1L).title("ADMIN").permissions(new HashSet<>()).build();
        user = User.builder()
                .id(1L)
                .username("admin")
                .password("encoded")
                .roles(Set.of(adminRole))
                .tokens(new HashSet<>())
                .build();
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("login: должен аутентифицировать пользователя и вернуть cookie с токенами")
    void login_ShouldReturnLoginResponseWithCookies() {
        LoginRequest request = new LoginRequest("admin", "admin");
        Authentication auth = mock(Authentication.class);
        Token access = new Token(TokenType.ACCESS, "acc-val", LocalDateTime.now().plusMinutes(5), false, user);
        Token refresh = new Token(TokenType.REFRESH, "ref-val", LocalDateTime.now().plusDays(7), false, user);
        HttpCookie accCookie = ResponseCookie.from("access_token", "acc-val").build();
        HttpCookie refCookie = ResponseCookie.from("refresh_token", "ref-val").build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(tokenProvider.validateToken(null)).thenReturn(false);
        when(tokenProvider.generateAccessToken(anyMap(), anyLong(), any(), any())).thenReturn(access);
        when(tokenProvider.generateRefreshToken(anyLong(), any(), any())).thenReturn(refresh);
        when(cookieUtil.createAccessTokenCookie("acc-val", 300L)).thenReturn(accCookie);
        when(cookieUtil.createRefreshTokenCookie("ref-val", 604800L)).thenReturn(refCookie);

        ResponseEntity<LoginResponse> response = authService.login(request, null, null);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().isLogged());
        verify(tokenRepository).saveAll(any());
    }

    @Test
    @DisplayName("refresh: должен выбрасывать RuntimeException при невалидном refresh-токене")
    void refresh_WhenInvalidToken_ShouldThrowException() {
        when(tokenProvider.validateToken("bad")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> authService.refresh("bad"));
    }

    @Test
    @DisplayName("logout: должен очищать контекст и удалять cookie")
    void logout_ShouldClearContextAndDeleteCookies() {
        when(tokenProvider.getUsernameFromToken("acc")).thenReturn("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(cookieUtil.deleteAccessTokenCookie()).thenReturn(ResponseCookie.from("access_token", "").maxAge(0).build());
        when(cookieUtil.deleteRefreshTokenCookie()).thenReturn(ResponseCookie.from("refresh_token", "").maxAge(0).build());

        ResponseEntity<LoginResponse> response = authService.logout("acc", "ref");

        assertNotNull(response.getBody());
        assertFalse(response.getBody().isLogged());
    }

    @Test
    @DisplayName("getUserLoggedInfo: должен возвращать данные авторизованного пользователя")
    void getUserLoggedInfo_ShouldReturnUserLoggedDto() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        UserLoggedDto dto = authService.getUserLoggedInfo();

        assertEquals("admin", dto.username());
    }
}
