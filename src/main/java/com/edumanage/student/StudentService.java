package com.edumanage.student;

import com.edumanage.common.audit.AuditService;
import com.edumanage.common.exception.EduManageException;
import com.edumanage.common.exception.ResourceNotFoundException;
import com.edumanage.student.dto.BulkImportResult;
import com.edumanage.student.dto.PromoteStudentsRequest;
import com.edumanage.student.dto.Student360Response;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.edumanage.student.dto.StudentIdCardResponse;
import com.edumanage.tenant.entity.School;
import com.edumanage.tenant.repository.SchoolRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {

    private final StudentRepository students;
    private final JdbcTemplate jdbcTemplate;
    private final AuditService auditService;
    private final SchoolRepository schoolRepository;

    public StudentService(
            StudentRepository students,
            JdbcTemplate jdbcTemplate,
            AuditService auditService,
            SchoolRepository schoolRepository) {
        this.students = students;
        this.jdbcTemplate = jdbcTemplate;
        this.auditService = auditService;
        this.schoolRepository = schoolRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentController.StudentResponse> listActive(UUID tenantId) {
        return students.findAllByTenantIdAndStatusOrderByFirstNameAsc(tenantId, "ACTIVE")
                .stream()
                .map(StudentController.StudentResponse::from)
                .toList();
    }

    @Transactional
    public StudentController.StudentResponse create(UUID tenantId, StudentRequest request) {
        Student saved = students.save(Student.create(tenantId, request));
        return StudentController.StudentResponse.from(saved);
    }

    @Transactional
    public StudentController.StudentResponse update(UUID tenantId, UUID id, StudentRequest request) {
        Student student = students.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        student.update(request);
        return StudentController.StudentResponse.from(students.save(student));
    }

    @Transactional
    public void deactivate(UUID tenantId, UUID id) {
        Student student = students.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        student.deactivate();
        students.save(student);
    }

    @Transactional
    public int promoteStudents(
            UUID tenantId,
            PromoteStudentsRequest request,
            String actorEmail,
            String actorRole
    ) {
        int count = 0;
        String targetSection = (request.targetSectionName() == null || request.targetSectionName().isBlank())
                ? null
                : request.targetSectionName().trim();

        for (UUID studentId : request.studentIds()) {
            Student student = students.findByIdAndTenantId(studentId, tenantId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + studentId));

            String prevClass = student.getClassName();
            String prevSection = student.getSectionName();

            student.setClassName(request.targetClassName().trim());
            student.setSectionName(targetSection);
            students.save(student);

            jdbcTemplate.update(
                    """
                    INSERT INTO student_lifecycle_events
                        (tenant_id, student_id, event_type, from_class, from_section, to_class, to_section, academic_year_label, remarks, performed_by)
                    VALUES (?, ?, 'PROMOTED', ?, ?, ?, ?, ?, ?, ?)
                    """,
                    tenantId,
                    studentId,
                    prevClass,
                    prevSection,
                    request.targetClassName().trim(),
                    targetSection,
                    request.academicYearLabel(),
                    request.remarks(),
                    actorEmail
            );
            count++;
        }

        auditService.record(
                tenantId,
                actorEmail,
                actorRole,
                "STUDENT_PROMOTED",
                "STUDENT",
                null,
                "Promoted " + count + " student(s) to " + request.targetClassName().trim(),
                null
        );
        return count;
    }

    @Transactional
    public BulkImportResult importStudentsCsv(
            UUID tenantId,
            MultipartFile file,
            String actorEmail,
            String actorRole
    ) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV file is empty");
        }

        int totalRows = 0;
        int importedCount = 0;
        int skippedCount = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            int rowNum = 0;

            while ((line = reader.readLine()) != null) {
                rowNum++;
                if (line.isBlank()) continue;

                if (isHeader) {
                    isHeader = false;
                    if (line.toLowerCase().contains("admissionnumber")) {
                        continue;
                    }
                }

                totalRows++;
                String[] cols = line.split(",", -1);
                String admissionNumber = cols.length > 0 ? cols[0].trim() : "";
                String firstName = cols.length > 1 ? cols[1].trim() : "";

                if (admissionNumber.isBlank() || firstName.isBlank()) {
                    skippedCount++;
                    errors.add("Row " + rowNum + ": admissionNumber and firstName are required");
                    continue;
                }

                String lastName = cols.length > 2 ? emptyToNull(cols[2]) : null;
                LocalDate dob = (cols.length > 3 && !cols[3].isBlank()) ? LocalDate.parse(cols[3].trim()) : null;
                String gender = cols.length > 4 ? emptyToNull(cols[4]) : null;
                String className = cols.length > 5 ? emptyToNull(cols[5]) : null;
                String sectionName = cols.length > 6 ? emptyToNull(cols[6]) : null;
                String guardianName = cols.length > 7 ? emptyToNull(cols[7]) : null;
                String guardianPhone = cols.length > 8 ? emptyToNull(cols[8]) : null;
                String address = cols.length > 9 ? emptyToNull(cols[9]) : null;

                try {
                    StudentRequest req = new StudentRequest(
                            admissionNumber, firstName, lastName, dob, gender,
                            className, sectionName, guardianName, guardianPhone, address
                    );
                    students.save(Student.create(tenantId, req));
                    importedCount++;
                } catch (Exception ex) {
                    skippedCount++;
                    errors.add("Row " + rowNum + " (" + admissionNumber + "): " + ex.getMessage());
                }
            }
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to parse CSV: " + ex.getMessage());
        }

        auditService.record(
                tenantId,
                actorEmail,
                actorRole,
                "STUDENTS_IMPORTED",
                "STUDENT",
                null,
                "CSV import: " + importedCount + " imported, " + skippedCount + " skipped",
                null
        );

        return new BulkImportResult(totalRows, importedCount, skippedCount, errors);
    }

    @Transactional(readOnly = true)
    public Student360Response getStudent360(UUID tenantId, UUID id) {
        Student student = students.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        Long totalInvoices = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM fee_invoices WHERE tenant_id = ? AND student_id = ?",
                Long.class, tenantId, id
        );
        Long paidInvoices = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM fee_invoices WHERE tenant_id = ? AND student_id = ? AND status = 'PAID'",
                Long.class, tenantId, id
        );

        List<Student360Response.LifecycleEventDto> history = jdbcTemplate.query(
                """
                SELECT id, event_type, from_class, from_section, to_class, to_section,
                       academic_year_label, remarks, performed_by, created_at::text
                FROM student_lifecycle_events
                WHERE tenant_id = ? AND student_id = ?
                ORDER BY created_at DESC
                """,
                (rs, rowNum) -> new Student360Response.LifecycleEventDto(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("event_type"),
                        rs.getString("from_class"),
                        rs.getString("from_section"),
                        rs.getString("to_class"),
                        rs.getString("to_section"),
                        rs.getString("academic_year_label"),
                        rs.getString("remarks"),
                        rs.getString("performed_by"),
                        rs.getString("created_at")
                ),
                tenantId, id
        );

        String fullName = (student.getFirstName() + " " + (student.getLastName() == null ? "" : student.getLastName())).trim();

        return new Student360Response(
                student.getId(),
                student.getAdmissionNumber(),
                fullName,
                student.getClassName(),
                student.getSectionName(),
                student.getStatus(),
                totalInvoices == null ? 0L : totalInvoices,
                paidInvoices == null ? 0L : paidInvoices,
                0.0,
                history
        );
    }
    @Transactional(readOnly = true)
    public StudentIdCardResponse getIdCard(UUID tenantId, UUID studentId, String schoolName) {
        Student s = students.findByIdAndTenantId(studentId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        String fullName = s.getLastName() == null || s.getLastName().isBlank()
                ? s.getFirstName()
                : s.getFirstName() + " " + s.getLastName().trim();

        String verificationCode = "EDU-" + tenantId.toString().substring(0, 8).toUpperCase()
                + "-" + s.getAdmissionNumber().trim().toUpperCase();
        boolean hasPhoto = s.getPhotoData() != null && s.getPhotoData().length > 0;

        String resolvedSchoolName = resolveSchoolName(tenantId, schoolName);

        return new StudentIdCardResponse(
                s.getId(),
                tenantId,
                resolvedSchoolName,
                s.getAdmissionNumber(),
                fullName,
                s.getDateOfBirth(),
                s.getGender(),
                s.getClassName(),
                s.getSectionName(),
                s.getGuardianName(),
                s.getGuardianPhone(),
                s.getAddress(),
                s.getStatus(),
                verificationCode,
                Instant.now(),
                hasPhoto
        );
    }
        public String renderIdCardSvg(StudentIdCardResponse card) {
        return renderIdCardSvg(card, null);
    }
    public String renderIdCardSvg(StudentIdCardResponse card, StudentPhoto photoOrNull) {
        String classSection = ((card.className() == null ? "" : card.className()) + " "
                + (card.sectionName() == null ? "" : card.sectionName())).trim();
        if (classSection.isEmpty()) classSection = "—";

        String initials = (card.fullName() == null || card.fullName().isBlank())
                ? "S"
                : card.fullName().trim().substring(0, 1).toUpperCase();

        boolean hasPhoto = photoOrNull != null
                && photoOrNull.data() != null
                && photoOrNull.data().length > 0;

        String defsExtra = hasPhoto
                ? """
                    <clipPath id="photoClip">
                      <circle cx="92" cy="168" r="44"/>
                    </clipPath>
                    """
                : "";

        String avatarBlock = hasPhoto
                ? """
                    <image href="data:%s;base64,%s" x="48" y="124" width="88" height="88" preserveAspectRatio="xMidYMid slice" clip-path="url(#photoClip)"/>
                    <circle cx="92" cy="168" r="44" fill="none" stroke="#94a3b8" stroke-width="2"/>
                    """.formatted(
                escapeXml(photoOrNull.contentType() == null ? "image/jpeg" : photoOrNull.contentType()),
                java.util.Base64.getEncoder().encodeToString(photoOrNull.data())
        )
                : """
                    <circle cx="92" cy="168" r="44" fill="#e2e8f0" stroke="#94a3b8" stroke-width="2"/>
                    <text x="92" y="180" text-anchor="middle" fill="#0f172a" font-family="Arial, sans-serif" font-size="34" font-weight="bold">%s</text>
                    """.formatted(escapeXml(initials));

        return """
            <svg xmlns="http://www.w3.org/2000/svg" width="540" height="320" viewBox="0 0 540 320">
              <defs>
                <linearGradient id="hdr" x1="0" y1="0" x2="1" y2="0">
                  <stop offset="0%%" stop-color="#0f172a"/>
                  <stop offset="100%%" stop-color="#1e3a8a"/>
                </linearGradient>
                %s
              </defs>
              <rect x="0" y="0" width="540" height="320" rx="18" fill="#ffffff" stroke="#cbd5e1" stroke-width="2"/>
              <rect x="0" y="0" width="540" height="76" rx="18" fill="url(#hdr)"/>
              <rect x="0" y="56" width="540" height="20" fill="url(#hdr)"/>
              <text x="28" y="36" fill="#ffffff" font-family="Arial, sans-serif" font-size="20" font-weight="bold">%s</text>
              <text x="28" y="60" fill="#cbd5e1" font-family="Arial, sans-serif" font-size="12" letter-spacing="1.5">STUDENT IDENTITY CARD</text>

              %s

              <text x="160" y="128" fill="#0f172a" font-family="Arial, sans-serif" font-size="22" font-weight="bold">%s</text>
              <text x="160" y="154" fill="#475569" font-family="Arial, sans-serif" font-size="14">Adm No: %s  |  Class: %s</text>
              <text x="160" y="180" fill="#475569" font-family="Arial, sans-serif" font-size="14">Guardian: %s</text>
              <text x="160" y="204" fill="#475569" font-family="Arial, sans-serif" font-size="14">Phone: %s</text>
              <text x="160" y="228" fill="#64748b" font-family="Arial, sans-serif" font-size="12">Status: %s</text>

              <line x1="28" y1="262" x2="512" y2="262" stroke="#e2e8f0" stroke-width="1.5"/>
              <text x="28" y="290" fill="#334155" font-family="monospace" font-size="13">VERIFY: %s</text>
              <text x="512" y="290" text-anchor="end" fill="#64748b" font-family="Arial, sans-serif" font-size="11">EduNexa ERP</text>
            </svg>
            """.formatted(
                defsExtra,
                escapeXml(card.schoolName()),
                avatarBlock,
                escapeXml(card.fullName()),
                escapeXml(card.admissionNumber()),
                escapeXml(classSection),
                escapeXml(card.guardianName() == null ? "—" : card.guardianName()),
                escapeXml(card.guardianPhone() == null ? "—" : card.guardianPhone()),
                escapeXml(card.status() == null ? "ACTIVE" : card.status()),
                escapeXml(card.verificationCode())
        );
    }

    @Transactional
    public void uploadPhoto(UUID tenantId, UUID studentId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Photo file is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !List.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {
            throw new IllegalArgumentException("Only JPEG, PNG, or WebP images are allowed");
        }
        if (file.getSize() > 2L * 1024 * 1024) {
            throw new IllegalArgumentException("Photo must be 2 MB or smaller");
        }

        Student s = students.findByIdAndTenantId(studentId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        try {
            s.setPhotoContentType(contentType);
            s.setPhotoData(file.getBytes());
        } catch (IOException e) {
            throw new EduManageException(HttpStatus.INTERNAL_SERVER_ERROR, "PHOTO_READ_FAILED", "Unable to read photo file") {};
        }
    }

    //added photo
    @Transactional(readOnly = true)
    public StudentPhoto getPhoto(UUID tenantId, UUID studentId) {
        Student s = students.findByIdAndTenantId(studentId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (s.getPhotoData() == null || s.getPhotoData().length == 0) {
            throw new ResourceNotFoundException("Student photo not uploaded");
        }
        return new StudentPhoto(
                s.getPhotoContentType() == null ? "image/jpeg" : s.getPhotoContentType(),
                s.getPhotoData()
        );
    }
    private String resolveSchoolName(UUID tenantId, String fallbackName) {
        if (tenantId != null) {
            String dbName = schoolRepository.findById(tenantId)
                    .map(School::getName)
                    .filter(name -> name != null && !name.isBlank())
                    .orElse(null);
            if (dbName != null) {
                return dbName;
            }
        }
        if (fallbackName != null && !fallbackName.isBlank()) {
            return fallbackName;
        }
        return "School";
    }
    public record StudentPhoto(String contentType, byte[] data) {}

    private static String escapeXml(String v) {
        return v.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private String emptyToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }
}