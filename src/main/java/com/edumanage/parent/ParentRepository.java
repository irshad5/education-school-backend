package com.edumanage.parent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentRepository extends JpaRepository<Parent, UUID> {
    List<Parent> findAllByTenantIdOrderByFullNameAsc(UUID tenantId);
    Optional<Parent> findByIdAndTenantId(UUID id, UUID tenantId);
//    void deleteByTenantIdAndParentIdAndStudentId(UUID tenantId, UUID parentId, UUID studentId);
}