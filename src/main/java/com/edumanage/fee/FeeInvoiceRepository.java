package com.edumanage.fee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeeInvoiceRepository extends JpaRepository<FeeInvoice, UUID> {
    List<FeeInvoice> findAllByTenantIdOrderByDueDateDescCreatedAtDesc(UUID tenantId);
    Optional<FeeInvoice> findByIdAndTenantId(UUID id, UUID tenantId);
    List<FeeInvoice> findAllByTenantIdAndStudentId(UUID tenantId, UUID studentId);
}