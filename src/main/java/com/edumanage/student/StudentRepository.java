package com.edumanage.student;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, UUID> {
    List<Student> findAllByTenantIdAndStatusOrderByFirstNameAsc(UUID tenantId, String status);
    Optional<Student> findByIdAndTenantId(UUID id, UUID tenantId);
}
