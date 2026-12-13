package com.edumanage.academic.dto;

import java.util.UUID;

public record SectionResponse(
        UUID id,
        UUID classId,
        String name,
        String roomNumber,
        int capacity
) {
}
