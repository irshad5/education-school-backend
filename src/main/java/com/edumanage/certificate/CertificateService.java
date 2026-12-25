package com.edumanage.certificate;

import com.edumanage.certificate.CertificateDtos.BonafideCertificateRequest;
import com.edumanage.certificate.CertificateDtos.CertificateResponse;
import com.edumanage.certificate.CertificateDtos.CertificateVerificationResponse;
import com.edumanage.certificate.CertificateDtos.IssueExamCompletionRequest;
import com.edumanage.certificate.CertificateDtos.TransferCertificateRequest;
import com.edumanage.fee.FeeInvoice;
import com.edumanage.fee.FeeInvoiceRepository;
import com.edumanage.student.Student;
import com.edumanage.student.StudentRepository;
import com.edumanage.tenant.entity.School;
import com.edumanage.tenant.repository.SchoolRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CertificateService {

    private final CertificateRepository certificates;
    private final StudentRepository students;
    private final SchoolRepository schools;
    private final FeeInvoiceRepository feeInvoices;
    private final ObjectMapper objectMapper;

    public CertificateService(
            CertificateRepository certificates,
            StudentRepository students,
            SchoolRepository schools,
            FeeInvoiceRepository feeInvoices,
            ObjectMapper objectMapper
    ) {
        this.certificates = certificates;
        this.students = students;
        this.schools = schools;
        this.feeInvoices = feeInvoices;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CertificateResponse issueExamCompletion(
            UUID tenantId,
            String issuedByEmail,
            IssueExamCompletionRequest req
    ) {
        Student student = students.findByIdAndTenantId(req.studentId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));
        School school = schools.findById(tenantId).orElse(null);

        Instant now = Instant.now();
        String yearPart = (req.academicYear() != null && !req.academicYear().isBlank())
                ? req.academicYear().trim().replaceAll("\\s+", "-")
                : "GEN";
        String certNumber = "CERT-EXAM-" + yearPart + "-" + now.toEpochMilli();
        String verifyCode = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        ObjectNode meta = objectMapper.createObjectNode();
        meta.put("courseOrExamTitle", safeOrDefault(req.courseOrExamTitle(), "Annual Examination"));
        meta.put("gradeOrPercentage", safeOrDefault(req.gradeOrPercentage(), "—"));
        meta.put("resultStatus", safeOrDefault(req.resultStatus(), "COMPLETED"));

        Certificate cert = new Certificate();
        cert.setTenantId(tenantId);
        cert.setStudentId(student.getId());
        cert.setCertificateType(CertificateType.EXAM_COMPLETION);
        cert.setCertificateNumber(certNumber);
        cert.setVerificationCode(verifyCode);
        cert.setAcademicYear(blankToNull(req.academicYear()));
        cert.setTitle(safeOrDefault(req.courseOrExamTitle(), "Exam / Course Completion Certificate"));
        cert.setPurpose(safeOrDefault(req.purpose(), "Academic Record"));
        cert.setRemarks(blankToNull(req.remarks()));
        cert.setMetadataJson(meta.toString());
        cert.setIssuedAt(now);
        cert.setIssuedBy(issuedByEmail);
        cert.setCreatedAt(now);

        return toResponse(certificates.save(cert), student, school);
    }

    @Transactional
    public CertificateResponse issueTransferCertificate(
            UUID tenantId,
            String issuedBy,
            TransferCertificateRequest req
    ) {
        Student student = students.findByIdAndTenantId(req.studentId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));
        School school = schools.findById(tenantId).orElse(null);

        BigDecimal pendingBalance = calculatePendingFeeBalance(tenantId, student.getId());
        if (pendingBalance.compareTo(BigDecimal.ZERO) > 0 && !req.forceOverride()) {
            throw new IllegalArgumentException(
                    "Student has pending fee balance of ₹" + pendingBalance
                            + ". Clear dues or enable override."
            );
        }

        Instant now = Instant.now();
        String yearPart = req.academicYear().trim().replaceAll("\\s+", "-");
        String certNumber = "CERT-TC-" + yearPart + "-" + now.toEpochMilli();
        String verificationCode = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("feeSnapshotPending", pendingBalance.toPlainString());
        meta.put("overrideUsed", req.forceOverride());
        meta.put("reasonForLeaving", blankToNull(req.reasonForLeaving()));
        meta.put("conduct", blankToNull(req.conduct()));
        meta.put("lastAttendanceDate", blankToNull(req.lastAttendanceDate()));
        meta.put("promotedToClass", blankToNull(req.promotedToClass()));

        Certificate cert = new Certificate();
        cert.setTenantId(tenantId);
        cert.setStudentId(student.getId());
        cert.setCertificateType(CertificateType.TRANSFER_TC);
        cert.setCertificateNumber(certNumber);
        cert.setVerificationCode(verificationCode);
        cert.setAcademicYear(req.academicYear().trim());
        cert.setTitle("Transfer Certificate (TC)");
        cert.setPurpose(blankToNull(req.reasonForLeaving()));
        cert.setRemarks(blankToNull(req.remarks()));
        cert.setMetadataJson(writeJson(meta));
        cert.setIssuedBy(issuedBy);
        cert.setIssuedAt(now);
        cert.setCreatedAt(now);

        return toResponse(certificates.save(cert), student, school);
    }

    @Transactional
    public CertificateResponse issueBonafideCertificate(
            UUID tenantId,
            String issuedBy,
            BonafideCertificateRequest req
    ) {
        Student student = students.findByIdAndTenantId(req.studentId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));
        School school = schools.findById(tenantId).orElse(null);

        Instant now = Instant.now();
        String yearPart = req.academicYear().trim().replaceAll("\\s+", "-");
        String certNumber = "CERT-BON-" + yearPart + "-" + now.toEpochMilli();
        String verificationCode = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        Certificate cert = new Certificate();
        cert.setTenantId(tenantId);
        cert.setStudentId(student.getId());
        cert.setCertificateType(CertificateType.BONAFIDE);
        cert.setCertificateNumber(certNumber);
        cert.setVerificationCode(verificationCode);
        cert.setAcademicYear(req.academicYear().trim());
        cert.setTitle("Bonafide Certificate");
        cert.setPurpose(blankToNull(req.purpose()));
        cert.setRemarks(blankToNull(req.remarks()));
        cert.setMetadataJson("{}");
        cert.setIssuedBy(issuedBy);
        cert.setIssuedAt(now);
        cert.setCreatedAt(now);

        return toResponse(certificates.save(cert), student, school);
    }

    @Transactional
    public CertificateResponse revoke(UUID tenantId, UUID certificateId, String reason) {
        Certificate cert = certificates.findByIdAndTenantId(certificateId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Certificate not found"));

        if (cert.getRevokedAt() == null) {
            cert.setRevokedAt(Instant.now());
            if (reason != null && !reason.isBlank()) {
                String existing = cert.getRemarks();
                cert.setRemarks((existing != null && !existing.isBlank() ? existing + " | " : "")
                        + "REVOKED: " + reason.trim());
            }
            certificates.save(cert);
        }

        Student student = students.findByIdAndTenantId(cert.getStudentId(), tenantId).orElse(null);
        School school = schools.findById(tenantId).orElse(null);
        return toResponse(cert, student, school);
    }

    @Transactional(readOnly = true)
    public CertificateVerificationResponse verifyByCode(String verificationCode) {
        Certificate cert = certificates.findByVerificationCode(verificationCode.trim().toUpperCase())
                .orElseThrow(() -> new NoSuchElementException("Certificate not found"));

        Student student = students.findById(cert.getStudentId())
                .orElseThrow(() -> new NoSuchElementException("Student not found"));

        String fullName = (student.getFirstName()
                + (student.getLastName() != null ? " " + student.getLastName() : "")).trim();

        return new CertificateVerificationResponse(
                cert.getCertificateNumber(),
                cert.getCertificateType().name(),
                fullName,
                student.getAdmissionNumber(),
                cert.getAcademicYear(),
                cert.getIssuedAt(),
                cert.getRevokedAt(),
                cert.getRevokedAt() == null
        );
    }

    @Transactional(readOnly = true)
    public List<CertificateResponse> list(UUID tenantId, UUID studentId) {
        List<Certificate> rows = (studentId != null)
                ? certificates.findAllByTenantIdAndStudentIdOrderByIssuedAtDesc(tenantId, studentId)
                : certificates.findAllByTenantIdOrderByIssuedAtDesc(tenantId);

        Map<UUID, Student> studentMap = students.findAllById(
                        rows.stream().map(Certificate::getStudentId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));

        School school = schools.findById(tenantId).orElse(null);
        return rows.stream()
                .map(c -> toResponse(c, studentMap.get(c.getStudentId()), school))
                .toList();
    }

    @Transactional(readOnly = true)
    public CertificateResponse getById(UUID tenantId, UUID id) {
        Certificate cert = certificates.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Certificate not found"));
        Student student = students.findByIdAndTenantId(cert.getStudentId(), tenantId).orElse(null);
        School school = schools.findById(tenantId).orElse(null);
        return toResponse(cert, student, school);
    }

    private CertificateResponse toResponse(Certificate c, Student s, School school) {
        String studentName = s != null
                ? (s.getFirstName() + (s.getLastName() != null ? " " + s.getLastName() : "")).trim()
                : "Unknown Student";
        String admissionNo = s != null ? s.getAdmissionNumber() : "—";
        String className = s != null
                ? (s.getClassName() + (s.getSectionName() != null ? " " + s.getSectionName() : "")).trim()
                : "—";
        String guardianName = (s != null && s.getGuardianName() != null) ? s.getGuardianName() : "—";

        String courseTitle = c.getTitle();
        String grade = "—";
        String status = "COMPLETED";
        BigDecimal feeSnapshotPending = BigDecimal.ZERO;
        if (c.getMetadataJson() != null && !c.getMetadataJson().isBlank()) {
            try {
                var node = objectMapper.readTree(c.getMetadataJson());
                courseTitle = node.path("courseOrExamTitle").asText(courseTitle);
                grade = node.path("gradeOrPercentage").asText(grade);
                status = node.path("resultStatus").asText(status);
                String pendingStr = node.path("feeSnapshotPending").asText("0");
                feeSnapshotPending = new BigDecimal(pendingStr);
            } catch (Exception ignored) {
                // Keep defaults if legacy metadata is malformed
            }
        }

        return new CertificateResponse(
                c.getId(),
                c.getTenantId(),
                school != null ? school.getName() : "School",
                school != null ? school.getSlug() : null,
                c.getStudentId(),
                studentName,
                admissionNo,
                className,
                guardianName,
                c.getCertificateType(),
                c.getCertificateNumber(),
                c.getVerificationCode(),
                c.getAcademicYear(),
                c.getTitle(),
                c.getPurpose(),
                c.getRemarks(),
                courseTitle,
                grade,
                status,
                feeSnapshotPending,
                c.getIssuedAt(),
                c.getIssuedBy(),
                c.getRevokedAt() != null
        );
    }

    private BigDecimal calculatePendingFeeBalance(UUID tenantId, UUID studentId) {
        List<FeeInvoice> studentInvoices = feeInvoices.findAllByTenantIdAndStudentId(tenantId, studentId);
        return studentInvoices.stream()
                .filter(inv -> inv.getStatus() == null || !"CANCELLED".equalsIgnoreCase(inv.getStatus().toString()))
                .map(inv -> {
                    BigDecimal total = inv.getAmount() != null ? inv.getAmount() : BigDecimal.ZERO;
                    BigDecimal paid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
                    return total.subtract(paid).max(BigDecimal.ZERO);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String writeJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String safeOrDefault(String value, String fallback) {
        return (value != null && !value.isBlank()) ? value.trim() : fallback;
    }

    private String blankToNull(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }
}