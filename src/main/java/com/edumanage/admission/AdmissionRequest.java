package com.edumanage.admission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AdmissionRequest(
        @NotBlank @Size(max = 50) String applicationNumber,
        @NotBlank @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        LocalDate dateOfBirth,
        @Size(max = 20) String gender,
        @NotBlank @Size(max = 100) String targetClass,
        @Size(max = 100) String targetSection,
        @NotBlank @Size(max = 150) String guardianName,
        @NotBlank @Size(max = 40) String guardianPhone,
        String address,
        String notes
) {}