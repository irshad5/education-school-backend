package com.edumanage.teacher;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, UUID> {
    List<Teacher> findAllByTenantIdOrderByFirstNameAsc(UUID tenantId);
    Optional<Teacher> findByIdAndTenantId(UUID id, UUID tenantId);
}