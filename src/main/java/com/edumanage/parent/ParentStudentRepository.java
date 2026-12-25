package com.edumanage.parent;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentStudentRepository extends JpaRepository<ParentStudent, ParentStudentId> {
    List<ParentStudent> findAllByTenantIdAndParentId(UUID tenantId, UUID parentId);
    void deleteByTenantIdAndParentIdAndStudentId(UUID tenantId, UUID parentId, UUID studentId);
}