package com.edumanage.exam;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamResultRepository extends JpaRepository<ExamResult, UUID> {
    List<ExamResult> findAllByTenantIdAndExamIdOrderBySubjectAsc(UUID tenantId, UUID examId);
    Optional<ExamResult> findByTenantIdAndExamIdAndStudentIdAndSubjectIgnoreCase(
            UUID tenantId, UUID examId, UUID studentId, String subject
    );
}