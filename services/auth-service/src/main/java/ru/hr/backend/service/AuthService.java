package ru.hr.backend.service;

import ru.hr.backend.dto.LoginRequest;
import ru.hr.backend.dto.LoginResponse;
import ru.hr.backend.entity.AuthUser;
import ru.hr.backend.repository.AuthUserRepository;
import ru.hr.backend.config.RoleConstants;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hr.backend.dto.CreateAccountRequest;
import ru.hr.backend.dto.CreateAccountResponse;
import ru.hr.backend.entity.TemporaryPassword;
import ru.hr.backend.repository.TemporaryPasswordRepository;
import java.time.LocalDateTime;
import ru.hr.backend.dto.ChangePasswordRequest;
import java.util.UUID;

@Service
public class AuthService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TemporaryPasswordRepository temporaryPasswordRepository;
    private final EncryptionService encryptionService;
    private final TemporaryPasswordGenerator passwordGenerator;

    public AuthService(
            AuthUserRepository authUserRepository,
            TemporaryPasswordRepository temporaryPasswordRepository,
            PasswordEncoder passwordEncoder,
            EncryptionService encryptionService,
            TemporaryPasswordGenerator passwordGenerator) {

        this.authUserRepository = authUserRepository;
        this.temporaryPasswordRepository = temporaryPasswordRepository;
        this.passwordEncoder = passwordEncoder;
        this.encryptionService = encryptionService;
        this.passwordGenerator = passwordGenerator;
    }

    // Авторизация сотрудника
    @Transactional
    public LoginResponse login(LoginRequest request) {

        AuthUser user = authUserRepository.findByLogin(request.getLogin())
                .orElseThrow(() ->
                        new IllegalArgumentException("Неверный логин или пароль"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный логин или пароль");
        }

        // Создаём новую сессию
        UUID sessionId = UUID.randomUUID();

        user.setSessionId(sessionId);
        authUserRepository.save(user);

        return new LoginResponse(
                user.getEmployeeId(),
                user.getRoleId(),
                sessionId,
                "Авторизация прошла успешно"
        );
    }

    // Завершение сессии сотрудника
    @Transactional
    public void logout(Long employeeId, UUID sessionId) {

        AuthUser user = authUserRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден"));

        if (user.getSessionId() == null ||
                !user.getSessionId().equals(sessionId)) {
            throw new IllegalArgumentException("Недействительная сессия");
        }

        user.setSessionId(null);
        authUserRepository.save(user);
    }

    @Transactional
    public CreateAccountResponse createAccount(CreateAccountRequest request) {

        if (!RoleConstants.HR.equals(request.getRoleId())
                && !RoleConstants.EMPLOYEE.equals(request.getRoleId())) {
            throw new IllegalArgumentException("Недопустимый ID роли");
        }

        if (request.getEmployeeId() == null || request.getEmployeeId() <= 0) {
            throw new IllegalArgumentException("ID сотрудника должен быть положительным");
        }

        if (authUserRepository.existsById(request.getEmployeeId())) {
            throw new IllegalArgumentException(
                    "У сотрудника уже есть учётная запись"
            );
        }

        if (authUserRepository.existsByLogin(request.getLogin())) {
            throw new IllegalArgumentException(
                    "Такой логин уже занят"
            );
        }

        String temporaryPassword = passwordGenerator.generate();

        AuthUser user = new AuthUser();
        user.setEmployeeId(request.getEmployeeId());
        user.setRoleId(request.getRoleId());
        user.setLogin(request.getLogin());
        user.setPassword(passwordEncoder.encode(temporaryPassword));

        authUserRepository.save(user);

        TemporaryPassword temporaryPasswordEntity = new TemporaryPassword();
        temporaryPasswordEntity.setEmployeeId(request.getEmployeeId());
        temporaryPasswordEntity.setEncryptedPassword(
                encryptionService.encrypt(temporaryPassword)
        );
        temporaryPasswordEntity.setCreatedAt(LocalDateTime.now());

        temporaryPasswordRepository.save(temporaryPasswordEntity);

        return new CreateAccountResponse(
                user.getEmployeeId(),
                user.getLogin(),
                temporaryPassword,
                "Учётная запись успешно создана"
        );
    }

    @Transactional(readOnly = true)
    public String getLogin(Long employeeId) {
        return authUserRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"))
                .getLogin();
    }

    // Получение временного пароля сотрудника
    @Transactional(readOnly = true)
    public String getTemporaryPassword(Long employeeId) {

        TemporaryPassword temporaryPassword = temporaryPasswordRepository
                .findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Временный пароль не найден"
                        )
                );

        return encryptionService.decrypt(
                temporaryPassword.getEncryptedPassword()
        );
    }

    // Смена временного пароля сотрудника
    @Transactional
    public void changePassword(Long employeeId, ChangePasswordRequest request) {

        AuthUser user = authUserRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Пользователь не найден")
                );

        // Проверяем старый пароль
        if (!passwordEncoder.matches(
                request.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный старый пароль");
        }

        // Сохраняем новый пароль в виде BCrypt-хеша
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        // Force a fresh login after password change; the old session is no longer valid.
        user.setSessionId(null);
        authUserRepository.save(user);

        // Удаляем временный пароль, чтобы HR больше не мог его посмотреть
        temporaryPasswordRepository.deleteByEmployeeId(employeeId);
    }
}
