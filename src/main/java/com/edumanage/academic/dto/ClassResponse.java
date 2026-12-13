package com.edumanage.academic.dto;

import java.util.UUID;

public record ClassResponse(
        UUID id,
        UUID academicYearId,
        String name,
        String code,
        int sortOrder
) {
}
