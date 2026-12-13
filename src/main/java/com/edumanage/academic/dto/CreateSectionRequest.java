package com.edumanage.academic.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateSectionRequest(
        @NotNull UUID classId,
        @NotBlank @Size(max = 40) String name,
        @Size(max = 30) String roomNumber,
        @Min(1) int capacity
) {
}
