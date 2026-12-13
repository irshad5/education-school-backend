package com.edumanage.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record StudentRequest(
    @NotBlank @Size(max=50) String admissionNumber,
    @NotBlank @Size(max=100) String firstName,
    @Size(max=100) String lastName,
    LocalDate dateOfBirth,
    @Size(max=20) String gender,
    @Size(max=80) String className,
    @Size(max=40) String sectionName,
    @Size(max=160) String guardianName,
    @Pattern(regexp="^$|^[+0-9() -]{7,25}$", message="Invalid phone number") String guardianPhone,
    @Size(max=2000) String address
) {}
