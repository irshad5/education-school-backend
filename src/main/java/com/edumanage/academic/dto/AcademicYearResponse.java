package com.edumanage.academic.dto;

import java.time.LocalDate;
import java.util.UUID;

public record AcademicYearResponse(
        UUID id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        boolean current
) {
}
