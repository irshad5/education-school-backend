package com.edumanage.student;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "students")
public class Student {
    @Id
    private UUID id;
    @Column(name="tenant_id", nullable=false)
    private UUID tenantId;
    @Column(name="admission_number", nullable=false)
    private String admissionNumber;
    @Column(name="first_name", nullable=false)
    private String firstName;
    @Column(name="last_name")
    private String lastName;
    @Column(name="date_of_birth")
    private LocalDate dateOfBirth;
    private String gender;
    @Column(name="class_name")
    private String className;
    @Column(name="section_name")
    private String sectionName;
    @Column(name="guardian_name")
    private String guardianName;
    @Column(name="guardian_phone")
    private String guardianPhone;
    private String address;
    @Column(nullable=false)
    private String status;
    @Column(name="created_at", nullable=false)
    private Instant createdAt;
    @Column(name="updated_at", nullable=false)
    private Instant updatedAt;

    protected Student() {}

    public static Student create(UUID tenantId, StudentRequest request) {
        Student s = new Student();
        s.id = UUID.randomUUID();
        s.tenantId = tenantId;
        s.apply(request);
        s.status = "ACTIVE";
        s.createdAt = Instant.now();
        s.updatedAt = Instant.now();
        return s;
    }

    public void update(StudentRequest r) { apply(r); this.updatedAt = Instant.now(); }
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
    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
    public void deactivate() { this.status = "INACTIVE"; this.updatedAt = Instant.now(); }

    public UUID getId() { return id; }
    public String getAdmissionNumber() { return admissionNumber; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getGender() { return gender; }
    public String getClassName() { return className; }
    public String getSectionName() { return sectionName; }
    public String getGuardianName() { return guardianName; }
    public String getGuardianPhone() { return guardianPhone; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }
}
