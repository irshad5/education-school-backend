package com.edumanage.student.dto;

import java.util.List;
import java.util.UUID;

public record Student360Response(
        UUID studentId,
        String admissionNumber,
        String fullName,
        String className,
        String sectionName,
        String status,
        long totalInvoices,
        long paidInvoices,
        double attendancePercentage,
        List<LifecycleEventDto> history
) {
    public record LifecycleEventDto(
            UUID id,
            String eventType,
            String fromClass,
            String fromSection,
            String toClass,
            String toSection,
            String academicYearLabel,
            String remarks,
            String performedBy,
            String createdAt
    ) {
    }
}
