package ru.hr.backend.repository;

import ru.hr.backend.entity.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, Long> {

    // Поиск пользователя по логину
    Optional<AuthUser> findByLogin(String login);

    // Проверка существования логина
    boolean existsByLogin(String login);
}
