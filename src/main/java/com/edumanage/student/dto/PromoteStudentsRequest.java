package com.edumanage.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record PromoteStudentsRequest(
        @NotEmpty List<UUID> studentIds,
        @NotBlank String targetClassName,
        String targetSectionName,
        String academicYearLabel,
        String remarks
) {}

