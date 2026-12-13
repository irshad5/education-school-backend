package com.edumanage.attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, UUID> {
    List<AttendanceRecord> findAllByTenantIdAndAttendanceDate(UUID tenantId, LocalDate attendanceDate);
    Optional<AttendanceRecord> findByTenantIdAndStudentIdAndAttendanceDate(
            UUID tenantId, UUID studentId, LocalDate attendanceDate
    );
}