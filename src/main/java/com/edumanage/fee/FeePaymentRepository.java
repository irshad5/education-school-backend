package com.edumanage.fee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeePaymentRepository extends JpaRepository<FeePayment, UUID> {
    List<FeePayment> findAllByTenantIdAndInvoiceIdOrderByPaidAtDesc(UUID tenantId, UUID invoiceId);
    Optional<FeePayment> findByIdAndTenantId(UUID id, UUID tenantId);
    long countByTenantId(UUID tenantId);

}