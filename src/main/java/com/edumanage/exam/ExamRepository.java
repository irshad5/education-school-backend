package com.edumanage.exam;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, UUID> {
    List<Exam> findAllByTenantIdOrderByExamDateDescCreatedAtDesc(UUID tenantId);
    Optional<Exam> findByIdAndTenantId(UUID id, UUID tenantId);
}