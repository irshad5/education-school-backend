package com.edumanage.admission;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionRepository extends JpaRepository<Admission, UUID> {
    List<Admission> findAllByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    Optional<Admission> findByIdAndTenantId(UUID id, UUID tenantId);
}