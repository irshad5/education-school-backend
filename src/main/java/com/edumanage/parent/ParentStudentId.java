package com.edumanage.parent;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ParentStudentId implements Serializable {
    private UUID parentId;
    private UUID studentId;

    public ParentStudentId() {}

    public ParentStudentId(UUID parentId, UUID studentId) {
        this.parentId = parentId;
        this.studentId = studentId;
    }

    public UUID getParentId() { return parentId; }
    public UUID getStudentId() { return studentId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParentStudentId that)) return false;
        return Objects.equals(parentId, that.parentId) && Objects.equals(studentId, that.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parentId, studentId);
    }
}