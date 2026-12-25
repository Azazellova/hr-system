package ru.hr.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.hr.backend.entity.AuthUser;
import ru.hr.backend.repository.AuthUserRepository;

@Component
public class BootstrapHrInitializer implements ApplicationRunner {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${BOOTSTRAP_HR_EMPLOYEE_ID:}")
    private String employeeId;

    @Value("${BOOTSTRAP_HR_ROLE_ID:}")
    private String roleId;

    @Value("${BOOTSTRAP_HR_LOGIN:}")
    private String login;

    @Value("${BOOTSTRAP_HR_PASSWORD:}")
    private String password;

    public BootstrapHrInitializer(
            AuthUserRepository authUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.authUserRepository = authUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (employeeId.isBlank()
                || roleId.isBlank()
                || login.isBlank()
                || password.isBlank()) {
            return;
        }

        Long employeeIdValue = Long.parseLong(employeeId);
        Long roleIdValue = Long.parseLong(roleId);

        if (!roleIdValue.equals(RoleConstants.HR)) {
            throw new IllegalStateException(
                    "BOOTSTRAP_HR_ROLE_ID должен соответствовать роли HR"
            );
        }

        if (password.length() < 12) {
            throw new IllegalStateException(
                    "Пароль первоначального HR должен содержать минимум 12 символов"
            );
        }

        AuthUser existingUser = authUserRepository
                .findById(employeeIdValue)
                .orElse(null);

        if (existingUser != null) {
            if (!existingUser.getRoleId().equals(RoleConstants.HR)) {
                throw new IllegalStateException(
                        "Указанный employee_id уже занят пользователем с другой ролью"
                );
            }
            return;
        }

        if (authUserRepository.existsByLogin(login)) {
            throw new IllegalStateException(
                    "Указанный логин первоначального HR уже занят"
            );
        }

        AuthUser user = new AuthUser();
        user.setEmployeeId(employeeIdValue);
        user.setRoleId(roleIdValue);
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(password));

        authUserRepository.save(user);
    }
}
