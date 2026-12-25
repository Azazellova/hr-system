package ru.hr.backend.repository;

import ru.hr.backend.entity.TemporaryPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TemporaryPasswordRepository
        extends JpaRepository<TemporaryPassword, Long> {

    Optional<TemporaryPassword> findByEmployeeId(Long employeeId);

    void deleteByEmployeeId(Long employeeId);
}
