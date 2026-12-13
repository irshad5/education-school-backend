package com.edumanage.academic.repository;

import com.edumanage.academic.entity.ClassSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClassSectionRepository extends JpaRepository<ClassSection, UUID> {

    List<ClassSection> findAllByTenantIdAndClassIdOrderByNameAsc(
            UUID tenantId, UUID classId);

    boolean existsByTenantIdAndClassIdAndNameIgnoreCase(
            UUID tenantId, UUID classId, String name);

    Optional<ClassSection> findByIdAndTenantId(UUID id, UUID tenantId);
}