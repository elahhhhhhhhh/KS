package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import ru.university.retail.dto.ChangePasswordRequest;
import ru.university.retail.dto.LoginRequest;
import ru.university.retail.dto.LoginResponse;
import ru.university.retail.dto.UserDto;
import ru.university.retail.dto.UserLoggedDto;
import ru.university.retail.service.AuthService;
import ru.university.retail.service.UserService;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthenticationController controller;

    @Test
    @DisplayName("login: должен вызывать authService.login")
    void login_ShouldDelegateToAuthService() {
        LoginRequest req = new LoginRequest("admin", "admin");
        ResponseEntity<LoginResponse> expected = ResponseEntity.ok(new LoginResponse(true, "[ADMIN]"));
        when(authService.login(req, null, null)).thenReturn(expected);

        ResponseEntity<LoginResponse> result = controller.login(null, null, req);

        assertEquals(expected, result);
        verify(authService).login(req, null, null);
    }

    @Test
    @DisplayName("refreshToken: должен возвращать 404 если refreshToken отсутствует")
    void refreshToken_WhenNull_ShouldReturn404() {
        ResponseEntity<LoginResponse> result = controller.refreshToken(null);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
    }

    @Test
    @DisplayName("logout: должен вызывать authService.logout")
    void logout_ShouldDelegateToAuthService() {
        ResponseEntity<LoginResponse> expected = ResponseEntity.ok(new LoginResponse(false, "Logged out successfully"));
        when(authService.logout("acc", "ref")).thenReturn(expected);

        ResponseEntity<LoginResponse> result = controller.logout("acc", "ref");

        assertEquals(expected, result);
        verify(authService).logout("acc", "ref");
    }

    @Test
    @DisplayName("userLoggedInfo: должен возвращать данные текущего пользователя")
    void userLoggedInfo_ShouldReturnLoggedUser() {
        UserLoggedDto dto = new UserLoggedDto("admin", Set.of("ADMIN"), Set.of("PRODUCT:READ"));
        when(authService.getUserLoggedInfo()).thenReturn(dto);

        ResponseEntity<UserLoggedDto> result = controller.userLoggedInfo();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(dto, result.getBody());
    }

    @Test
    @DisplayName("changePassword: должен обновлять пароль при совпадении подтверждения и текущего пароля")
    void changePassword_WhenValid_ShouldUpdatePassword() {
        ChangePasswordRequest req = new ChangePasswordRequest("oldPass12", "newPass123", "newPass123");
        UserLoggedDto logged = new UserLoggedDto("admin", Set.of("ADMIN"), Set.of());
        UserDto userDto = new UserDto(1L, "admin", "encodedOld", Set.of("ADMIN"), Set.of());

        when(authService.getUserLoggedInfo()).thenReturn(logged);
        when(userService.getUser("admin")).thenReturn(userDto);
        when(passwordEncoder.matches("oldPass12", "encodedOld")).thenReturn(true);

        ResponseEntity<String> result = controller.changePassword(req);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(userService).updateUser(eq(1L), any(UserDto.class));
    }
}
