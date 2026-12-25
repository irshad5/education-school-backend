package com.edumanage.certificate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class CertificateDtos {
    private CertificateDtos() {}

    public record IssueExamCompletionRequest(
            @NotNull UUID studentId,
            @Size(max = 30) String academicYear,
            @Size(max = 160) String courseOrExamTitle,
            @Size(max = 80) String gradeOrPercentage,
            @Size(max = 40) String resultStatus, // PASSED, DISTINCTION, COMPLETED
            @Size(max = 255) String purpose,
            String remarks
    ) {}

    public record CertificateResponse(
            UUID id,
            UUID tenantId,
            String schoolName,
            String schoolSlug,
            UUID studentId,
            String studentName,
            String admissionNumber,
            String className,
            String guardianName,
            CertificateType certificateType,
            String certificateNumber,
            String verificationCode,
            String academicYear,
            String title,
            String purpose,
            String remarks,
            String courseOrExamTitle,
            String gradeOrPercentage,
            String resultStatus,
            BigDecimal feeSnapshotPending,
            Instant issuedAt,
            String issuedBy,
            boolean revoked
    ) {}
    public record TransferCertificateRequest(
            @NotNull UUID studentId,
            @NotBlank String academicYear,
            boolean forceOverride,
            String reasonForLeaving,
            String conduct,
            String lastAttendanceDate,
            String promotedToClass,
            String remarks
    ) {}

    public record BonafideCertificateRequest(
            @NotNull UUID studentId,
            @NotBlank String academicYear,
            String purpose,
            String remarks
    ) {}

    public record CertificateVerificationResponse(
            String certificateNumber,
            String certificateType,
            String studentName,
            String admissionNumber,
            String academicYear,
            Instant issuedAt,
            Instant revokedAt,
            boolean valid
    ) {}
}