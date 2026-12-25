package com.edumanage.student;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Student {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "admission_number", nullable = false)
    private String admissionNumber;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    private String gender;

    @Setter
    @Column(name = "class_name")
    private String className;

    @Setter
    @Column(name = "section_name")
    private String sectionName;

    @Column(name = "guardian_name")
    private String guardianName;

    @Column(name = "guardian_phone")
    private String guardianPhone;

    private String address;

    @Column(nullable = false)
    private String status;

    @Column(name = "photo_content_type")
    private String photoContentType;

    @Column(name = "photo_data")
    private byte[] photoData;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static Student create(UUID tenantId, StudentRequest request) {
        Student s = new Student();
        s.id = UUID.randomUUID();
        s.tenantId = tenantId;
        s.apply(request);
        s.status = "ACTIVE";
        Instant now = Instant.now();
        s.createdAt = now;
        s.updatedAt = now;
        return s;
    }

    public void update(StudentRequest request) {
        apply(request);
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.status = "INACTIVE";
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    private void apply(StudentRequest r) {
        this.admissionNumber = r.admissionNumber().trim();
        this.firstName = r.firstName().trim();
        this.lastName = blankToNull(r.lastName());
        this.dateOfBirth = r.dateOfBirth();
        this.gender = blankToNull(r.gender());
        this.className = blankToNull(r.className());
        this.sectionName = blankToNull(r.sectionName());
        this.guardianName = blankToNull(r.guardianName());
        this.guardianPhone = blankToNull(r.guardianPhone());
        this.address = blankToNull(r.address());
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}