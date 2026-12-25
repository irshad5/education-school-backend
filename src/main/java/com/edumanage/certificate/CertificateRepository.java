package com.edumanage.certificate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateRepository extends JpaRepository<Certificate, UUID> {
    List<Certificate> findAllByTenantIdOrderByIssuedAtDesc(UUID tenantId);
    List<Certificate> findAllByTenantIdAndStudentIdOrderByIssuedAtDesc(UUID tenantId, UUID studentId);
    Optional<Certificate> findByIdAndTenantId(UUID id, UUID tenantId);
    Optional<Certificate> findByVerificationCode(String verificationCode);
}