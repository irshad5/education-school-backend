package com.edumanage.parent;

import com.edumanage.parent.ParentDtos.ParentRequest;
import com.edumanage.parent.ParentDtos.ParentResponse;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.edumanage.student.Student;
import com.edumanage.student.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParentService {
    private final ParentRepository parents;
    private final ParentStudentRepository parentStudentRepository;
    private final StudentRepository studentRepository;

    public ParentService(ParentRepository parents, ParentStudentRepository parentStudentRepository, StudentRepository studentRepository) {
        this.parents = parents;
        this.parentStudentRepository = parentStudentRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<ParentResponse> list(UUID tenantId) {
        return parents.findAllByTenantIdOrderByFullNameAsc(tenantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ParentResponse create(UUID tenantId, ParentRequest req) {
        Instant now = Instant.now();
        Parent p = new Parent();
        p.setTenantId(tenantId);
        apply(p, req);
        p.setStatus("ACTIVE");
        p.setCreatedAt(now);
        p.setUpdatedAt(now);
        return toResponse(parents.save(p));
    }

    @Transactional
    public ParentResponse update(UUID tenantId, UUID id, ParentRequest req) {
        Parent p = parents.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Parent not found"));
        apply(p, req);
        p.setUpdatedAt(Instant.now());
        return toResponse(parents.save(p));
    }

    @Transactional
    public void deactivate(UUID tenantId, UUID id) {
        Parent p = parents.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Parent not found"));
        p.setStatus("INACTIVE");
        p.setUpdatedAt(Instant.now());
        parents.save(p);
    }

    private void apply(Parent p, ParentRequest req) {
        p.setFullName(req.fullName().trim());
        p.setRelationship(
                req.relationship() != null && !req.relationship().isBlank()
                        ? req.relationship().trim().toUpperCase()
                        : "GUARDIAN"
        );
        p.setEmail(trimOrNull(req.email()));
        p.setPhone(req.phone().trim());
        p.setOccupation(trimOrNull(req.occupation()));
        p.setAddress(trimOrNull(req.address()));
    }

    private ParentResponse toResponse(Parent p) {
        return new ParentResponse(
                p.getId(),
                p.getFullName(),
                p.getRelationship(),
                p.getEmail(),
                p.getPhone(),
                p.getOccupation(),
                p.getAddress(),
                p.getStatus()
        );
    }

    private String trimOrNull(String v) {
        return (v != null && !v.isBlank()) ? v.trim() : null;
    }
// sync student to parents
    @Transactional(readOnly = true)
    public List<ParentDtos.LinkedStudentResponse> listLinkedStudents(UUID tenantId, UUID parentId) {
        parents.findByIdAndTenantId(parentId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Parent not found"));

        List<UUID> studentIds = parentStudentRepository.findAllByTenantIdAndParentId(tenantId, parentId)
                .stream()
                .map(ParentStudent::getStudentId)
                .toList();

        if (studentIds.isEmpty()) return List.of();

        return studentRepository.findAllById(studentIds).stream()
                .filter(s -> tenantId.equals(s.getTenantId()))
                .map(s -> new ParentDtos.LinkedStudentResponse(
                        s.getId(),
                        s.getAdmissionNumber(),
                        (s.getFirstName() + (s.getLastName() != null ? " " + s.getLastName() : "")).trim(),
                        s.getClassName(),
                        s.getSectionName()
                ))
                .toList();
    }

    @Transactional
    public void linkStudent(UUID tenantId, UUID parentId, UUID studentId) {
        parents.findByIdAndTenantId(parentId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Parent not found"));
        studentRepository.findByIdAndTenantId(studentId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));

        ParentStudentId pk = new ParentStudentId(parentId, studentId);
        if (!parentStudentRepository.existsById(pk)) {
            parentStudentRepository.save(new ParentStudent(parentId, studentId, tenantId));
        }
    }

    @Transactional
    public void unlinkStudent(UUID tenantId, UUID parentId, UUID studentId) {
        parentStudentRepository.deleteByTenantIdAndParentIdAndStudentId(tenantId, parentId, studentId);
    }
}