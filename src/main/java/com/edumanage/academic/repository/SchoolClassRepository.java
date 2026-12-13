package com.edumanage.academic.repository;

import com.edumanage.academic.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, UUID> {

    List<SchoolClass> findAllByTenantIdAndAcademicYearIdOrderBySortOrderAscNameAsc(
            UUID tenantId, UUID academicYearId);

    boolean existsByTenantIdAndAcademicYearIdAndNameIgnoreCase(
            UUID tenantId, UUID academicYearId, String name);

    Optional<SchoolClass> findByIdAndTenantId(UUID id, UUID tenantId);
}