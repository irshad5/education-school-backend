package com.edumanage.parent;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "parent_students", schema = "public")
@IdClass(ParentStudentId.class)
public class ParentStudent {

    @Id
    @Column(name = "parent_id", nullable = false)
    private UUID parentId;

    @Id
    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    public ParentStudent() {}

    public ParentStudent(UUID parentId, UUID studentId, UUID tenantId) {
        this.parentId = parentId;
        this.studentId = studentId;
        this.tenantId = tenantId;
    }

    public UUID getParentId() { return parentId; }
    public UUID getStudentId() { return studentId; }
    public UUID getTenantId() { return tenantId; }
}