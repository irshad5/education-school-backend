package com.edumanage.attendance;

import com.edumanage.attendance.AttendanceDtos.AttendanceResponse;
import com.edumanage.attendance.AttendanceDtos.BulkAttendanceRequest;
import com.edumanage.security.TenantPrincipal;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final TenantPrincipal tenantPrincipal;

    public AttendanceController(AttendanceService attendanceService, TenantPrincipal tenantPrincipal) {
        this.attendanceService = attendanceService;
        this.tenantPrincipal = tenantPrincipal;
    }

    @GetMapping
    public List<AttendanceResponse> listByDate(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return attendanceService.listByDate(tenantPrincipal.tenantId(jwt), targetDate);
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN', 'TEACHER')")
    public List<AttendanceResponse> saveBulk(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody BulkAttendanceRequest request) {
        return attendanceService.saveBulk(tenantPrincipal.tenantId(jwt), request);
    }
}