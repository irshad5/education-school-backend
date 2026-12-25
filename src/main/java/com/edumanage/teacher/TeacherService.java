package com.edumanage.teacher;

import com.edumanage.teacher.TeacherDtos.TeacherRequest;
import com.edumanage.teacher.TeacherDtos.TeacherResponse;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeacherService {
    private final TeacherRepository teachers;

    public TeacherService(TeacherRepository teachers) {
        this.teachers = teachers;
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> list(UUID tenantId) {
        return teachers.findAllByTenantIdOrderByFirstNameAsc(tenantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TeacherResponse create(UUID tenantId, TeacherRequest req) {
        Instant now = Instant.now();
        Teacher t = new Teacher();
        t.setTenantId(tenantId);
        apply(t, req);
        t.setStatus("ACTIVE");
        t.setCreatedAt(now);
        t.setUpdatedAt(now);
        return toResponse(teachers.save(t));
    }

    @Transactional
    public TeacherResponse update(UUID tenantId, UUID id, TeacherRequest req) {
        Teacher t = teachers.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Teacher not found"));
        apply(t, req);
        t.setUpdatedAt(Instant.now());
        return toResponse(teachers.save(t));
    }

    @Transactional
    public void deactivate(UUID tenantId, UUID id) {
        Teacher t = teachers.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Teacher not found"));
        t.setStatus("INACTIVE");
        t.setUpdatedAt(Instant.now());
        teachers.save(t);
    }

    private void apply(Teacher t, TeacherRequest req) {
        t.setEmployeeCode(req.employeeCode().trim());
        t.setFirstName(req.firstName().trim());
        t.setLastName(trimOrNull(req.lastName()));
        t.setEmail(trimOrNull(req.email()));
        t.setPhone(trimOrNull(req.phone()));
        t.setQualification(trimOrNull(req.qualification()));
        t.setSubjects(trimOrNull(req.subjects()));
        t.setAssignedClass(trimOrNull(req.assignedClass()));
    }

    private TeacherResponse toResponse(Teacher t) {
        return new TeacherResponse(
                t.getId(),
                t.getEmployeeCode(),
                t.getFirstName(),
                t.getLastName(),
                t.getEmail(),
                t.getPhone(),
                t.getQualification(),
                t.getSubjects(),
                t.getAssignedClass(),
                t.getStatus()
        );
    }

    private String trimOrNull(String v) {
        return (v != null && !v.isBlank()) ? v.trim() : null;
    }
}