package com.edumanage.transport;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportRouteRepository extends JpaRepository<TransportRoute, UUID> {
    List<TransportRoute> findAllByTenantIdOrderByRouteNameAsc(UUID tenantId);
    Optional<TransportRoute> findByIdAndTenantId(UUID id, UUID tenantId);
}