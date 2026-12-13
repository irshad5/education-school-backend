package com.edumanage.academic.repository;

import com.edumanage.academic.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, UUID> {

    List<AcademicYear> findAllByTenantIdOrderByStartDateDesc(UUID tenantId);

    Optional<AcademicYear> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsByTenantIdAndNameIgnoreCase(UUID tenantId, String name);

    @Modifying
    @Query("UPDATE AcademicYear ay SET ay.current = false WHERE ay.tenantId = :tenantId AND ay.current = true")
    void clearCurrentForTenant(@Param("tenantId") UUID tenantId);
}