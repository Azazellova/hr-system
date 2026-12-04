package ru.hr.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.hr.backend.dto.*;
import ru.hr.backend.entity.AuthUser;
import ru.hr.backend.entity.TemporaryPassword;
import ru.hr.backend.repository.AuthUserRepository;
import ru.hr.backend.repository.TemporaryPasswordRepository;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование AuthService")
class AuthServiceTest {
    @Mock AuthUserRepository users;
    @Mock TemporaryPasswordRepository temporaryPasswords;
    @Mock PasswordEncoder encoder;
    @Mock EncryptionService encryption;
    @Mock TemporaryPasswordGenerator generator;
    @InjectMocks AuthService service;

    private AuthUser user;

    @BeforeEach
    void setUp() {
        user = new AuthUser();
        user.setEmployeeId(15L);
        user.setRoleId(2L);
        user.setLogin("employee15");
        user.setPassword("encoded-password");
    }

    @Test
    @DisplayName("Авторизация с правильными данными")
    void login_ValidCredentials_ReturnsSession() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setLogin("employee15"); request.setPassword("Password1!");
        when(users.findByLogin("employee15")).thenReturn(Optional.of(user));
        when(encoder.matches("Password1!", "encoded-password")).thenReturn(true);
        when(users.save(any(AuthUser.class))).thenAnswer(i -> i.getArgument(0));
        // Act
        LoginResponse response = service.login(request);
        // Assert
        assertEquals(15L, response.getEmployeeId());
        assertNotNull(response.getSessionId());
        assertEquals(response.getSessionId(), user.getSessionId());
        verify(users).save(user);
    }

    @Test
    void login_UnknownLogin_ThrowsException() {
        // Arrange
        LoginRequest request = new LoginRequest(); request.setLogin("missing"); request.setPassword("x");
        when(users.findByLogin("missing")).thenReturn(Optional.empty());
        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.login(request));
    }

    @Test
    void login_WrongPassword_ThrowsException() {
        LoginRequest request = new LoginRequest(); request.setLogin("employee15"); request.setPassword("wrong");
        when(users.findByLogin("employee15")).thenReturn(Optional.of(user));
        when(encoder.matches("wrong", "encoded-password")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.login(request));
    }

    @Test
    void logout_ValidSession_ClearsSession() {
        UUID session = UUID.randomUUID(); user.setSessionId(session);
        when(users.findById(15L)).thenReturn(Optional.of(user));
        when(users.save(any(AuthUser.class))).thenAnswer(i -> i.getArgument(0));
        // Act
        service.logout(15L, session);
        // Assert
        assertNull(user.getSessionId()); verify(users).save(user);
    }

    @Test
    void logout_InvalidSession_ThrowsException() {
        user.setSessionId(UUID.randomUUID()); when(users.findById(15L)).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> service.logout(15L, UUID.randomUUID()));
    }

    @Test
    void createAccount_ValidRequest_SavesUserAndTemporaryPassword() {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setEmployeeId(22L); request.setRoleId(2L); request.setLogin("newuser");
        when(users.existsById(22L)).thenReturn(false); when(users.existsByLogin("newuser")).thenReturn(false);
        when(generator.generate()).thenReturn("Temp123!pass");
        when(encoder.encode("Temp123!pass")).thenReturn("hash");
        when(encryption.encrypt("Temp123!pass")).thenReturn("encrypted");
        // Act
        CreateAccountResponse response = service.createAccount(request);
        // Assert
        assertEquals(22L, response.getEmployeeId());
        assertEquals("newuser", response.getLogin());
        assertEquals("Temp123!pass", response.getTemporaryPassword());
        verify(users).save(any(AuthUser.class)); verify(temporaryPasswords).save(any(TemporaryPassword.class));
    }

    @Test
    void createAccount_InvalidRole_ThrowsException() {
        CreateAccountRequest request = new CreateAccountRequest(); request.setEmployeeId(22L); request.setRoleId(99L); request.setLogin("newuser");
        assertThrows(IllegalArgumentException.class, () -> service.createAccount(request));
    }

    @Test
    void createAccount_NonPositiveEmployeeId_ThrowsException() {
        CreateAccountRequest request = new CreateAccountRequest(); request.setEmployeeId(0L); request.setRoleId(2L); request.setLogin("newuser");
        assertThrows(IllegalArgumentException.class, () -> service.createAccount(request));
    }

    @Test
    void createAccount_ExistingLogin_ThrowsException() {
        CreateAccountRequest request = new CreateAccountRequest(); request.setEmployeeId(22L); request.setRoleId(2L); request.setLogin("taken");
        when(users.existsById(22L)).thenReturn(false); when(users.existsByLogin("taken")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createAccount(request));
    }

    @Test
    void getTemporaryPassword_MissingPassword_ThrowsException() {
        when(temporaryPasswords.findByEmployeeId(15L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.getTemporaryPassword(15L));
    }

    @Test
    void changePassword_ValidOldPassword_UpdatesHashAndDeletesTemporary() {
        ChangePasswordRequest request = new ChangePasswordRequest(); request.setOldPassword("old"); request.setNewPassword("newPassword1!");
        when(users.findById(15L)).thenReturn(Optional.of(user)); when(encoder.matches("old", "encoded-password")).thenReturn(true);
        when(encoder.encode("newPassword1!")).thenReturn("new-hash");
        service.changePassword(15L, request);
        assertEquals("new-hash", user.getPassword()); assertNull(user.getSessionId());
        verify(temporaryPasswords).deleteByEmployeeId(15L);
    }

    @Test
    void changePassword_WrongOldPassword_ThrowsException() {
        ChangePasswordRequest request = new ChangePasswordRequest(); request.setOldPassword("wrong"); request.setNewPassword("newPassword1!");
        when(users.findById(15L)).thenReturn(Optional.of(user)); when(encoder.matches("wrong", "encoded-password")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.changePassword(15L, request));
    }
}
