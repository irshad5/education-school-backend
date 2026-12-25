package com.edumanage.teacher;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class TeacherDtos {
    private TeacherDtos() {}

    public record TeacherRequest(
            @NotBlank @Size(max = 50) String employeeCode,
            @NotBlank @Size(max = 100) String firstName,
            @Size(max = 100) String lastName,
            @Size(max = 150) String email,
            @Size(max = 40) String phone,
            @Size(max = 120) String qualification,
            @Size(max = 255) String subjects,
            @Size(max = 80) String assignedClass
    ) {}

    public record TeacherResponse(
            UUID id,
            String employeeCode,
            String firstName,
            String lastName,
            String email,
            String phone,
            String qualification,
            String subjects,
            String assignedClass,
            String status
    ) {}
}