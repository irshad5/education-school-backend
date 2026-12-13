package com.edumanage.attendance;

import com.edumanage.attendance.AttendanceDtos.AttendanceItemRequest;
import com.edumanage.attendance.AttendanceDtos.AttendanceResponse;
import com.edumanage.attendance.AttendanceDtos.BulkAttendanceRequest;
import com.edumanage.student.Student;
import com.edumanage.student.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("PRESENT", "ABSENT", "LATE", "EXCUSED");

    private final AttendanceRepository attendanceRepo;
    private final StudentRepository students;

    public AttendanceService(AttendanceRepository attendanceRepo, StudentRepository students) {
        this.attendanceRepo = attendanceRepo;
        this.students = students;
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> listByDate(UUID tenantId, LocalDate date) {
        List<Student> activeStudents = students.findAllByTenantIdAndStatusOrderByFirstNameAsc(tenantId, "ACTIVE");
        Map<UUID, AttendanceRecord> existingMap = attendanceRepo
                .findAllByTenantIdAndAttendanceDate(tenantId, date)
                .stream()
                .collect(Collectors.toMap(AttendanceRecord::getStudentId, Function.identity()));

        return activeStudents.stream()
                .map(s -> {
                    AttendanceRecord rec = existingMap.get(s.getId());
                    String fullName = (s.getFirstName() + (s.getLastName() != null ? " " + s.getLastName() : "")).trim();
                    return new AttendanceResponse(
                            rec != null ? rec.getId() : null,
                            s.getId(),
                            s.getAdmissionNumber(),
                            fullName,
                            s.getClassName(),
                            s.getSectionName(),
                            date,
                            rec != null ? rec.getStatus() : "PRESENT",
                            rec != null ? rec.getRemarks() : null
                    );
                })
                .toList();
    }

    @Transactional
    public List<AttendanceResponse> saveBulk(UUID tenantId, BulkAttendanceRequest req) {
        for (AttendanceItemRequest item : req.records()) {
            String normalizedStatus = item.status().trim().toUpperCase();
            if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
                throw new IllegalArgumentException("Invalid attendance status: " + item.status());
            }

            students.findByIdAndTenantId(item.studentId(), tenantId)
                    .orElseThrow(() -> new NoSuchElementException("Student not found: " + item.studentId()));

            AttendanceRecord record = attendanceRepo
                    .findByTenantIdAndStudentIdAndAttendanceDate(tenantId, item.studentId(), req.date())
                    .orElseGet(() -> {
                        AttendanceRecord created = new AttendanceRecord();
                        created.setTenantId(tenantId);
                        created.setStudentId(item.studentId());
                        created.setAttendanceDate(req.date());
                        return created;
                    });

            record.setStatus(normalizedStatus);
            record.setRemarks(item.remarks() != null && !item.remarks().isBlank() ? item.remarks().trim() : null);
            attendanceRepo.save(record);
        }

        return listByDate(tenantId, req.date());
    }
}