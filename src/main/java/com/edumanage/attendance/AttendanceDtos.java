package com.edumanage.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class AttendanceDtos {
    private AttendanceDtos() {}

    public record AttendanceItemRequest(
            @NotNull UUID studentId,
            @NotBlank @Size(max = 20) String status,
            @Size(max = 255) String remarks
    ) {}

    public record BulkAttendanceRequest(
            @NotNull LocalDate date,
            @NotEmpty List<@Valid AttendanceItemRequest> records
    ) {}

    public record AttendanceResponse(
            UUID id,
            UUID studentId,
            String admissionNumber,
            String studentName,
            String className,
            String sectionName,
            LocalDate attendanceDate,
            String status,
            String remarks
    ) {}
}