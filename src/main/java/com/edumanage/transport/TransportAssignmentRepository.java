package com.edumanage.transport;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportAssignmentRepository extends JpaRepository<TransportAssignment, UUID> {
    List<TransportAssignment> findAllByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    List<TransportAssignment> findAllByTenantIdAndRouteIdOrderByCreatedAtDesc(UUID tenantId, UUID routeId);
    Optional<TransportAssignment> findByTenantIdAndStudentId(UUID tenantId, UUID studentId);
    Optional<TransportAssignment> findByIdAndTenantId(UUID id, UUID tenantId);
    long countByTenantIdAndRouteIdAndStatus(UUID tenantId, UUID routeId, String status);
}