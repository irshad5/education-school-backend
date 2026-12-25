package com.edumanage.parent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class ParentDtos {
    private ParentDtos() {}

    public record ParentRequest(
            @NotBlank @Size(max = 150) String fullName,
            @Size(max = 40) String relationship,
            @Size(max = 150) String email,
            @NotBlank @Size(max = 40) String phone,
            @Size(max = 120) String occupation,
            String address
    ) {}

    public record ParentResponse(
            UUID id,
            String fullName,
            String relationship,
            String email,
            String phone,
            String occupation,
            String address,
            String status
    ) {}

    public record LinkedStudentResponse(
            UUID id,
            String admissionNumber,
            String fullName,
            String className,
            String sectionName
    ) {}

    public record LinkStudentRequest(
            @jakarta.validation.constraints.NotNull UUID studentId
    ) {}
}
