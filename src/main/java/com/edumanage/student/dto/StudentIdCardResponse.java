package com.edumanage.student.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StudentIdCardResponse(
        UUID studentId,
        UUID tenantId,
        String schoolName,
        String admissionNumber,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String className,
        String sectionName,
        String guardianName,
        String guardianPhone,
        String address,
        String status,
        String verificationCode,
        Instant issuedAt,
        boolean hasPhoto
) {}