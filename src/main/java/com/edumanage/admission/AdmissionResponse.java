package com.edumanage.admission;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AdmissionResponse(
        UUID id,
        String applicationNumber,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String gender,
        String targetClass,
        String targetSection,
        String guardianName,
        String guardianPhone,
        String address,
        String status,
        String notes,
        Instant createdAt
) {
    static AdmissionResponse from(Admission a) {
        return new AdmissionResponse(
                a.getId(), a.getApplicationNumber(), a.getFirstName(), a.getLastName(),
                a.getDateOfBirth(), a.getGender(), a.getTargetClass(), a.getTargetSection(),
                a.getGuardianName(), a.getGuardianPhone(), a.getAddress(), a.getStatus(),
                a.getNotes(), a.getCreatedAt()
        );
    }
}