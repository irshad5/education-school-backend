package com.edumanage.certificate;

import com.edumanage.certificate.CertificateDtos.CertificateResponse;
import com.edumanage.certificate.CertificateDtos.BonafideCertificateRequest;
import com.edumanage.certificate.CertificateDtos.TransferCertificateRequest;
import com.edumanage.certificate.CertificateDtos.IssueExamCompletionRequest;
import com.edumanage.security.TenantPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/certificates")
public class CertificateController {

    private final CertificateService certificateService;
    private final TenantPrincipal tenantPrincipal;

    public CertificateController(CertificateService certificateService, TenantPrincipal tenantPrincipal) {
        this.certificateService = certificateService;
        this.tenantPrincipal = tenantPrincipal;
    }

    @GetMapping
    public List<CertificateResponse> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID studentId
    ) {
        return certificateService.list(tenantPrincipal.tenantId(jwt), studentId);
    }

    @GetMapping("/{id}")
    public CertificateResponse getById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        return certificateService.getById(tenantPrincipal.tenantId(jwt), id);
    }

    @PostMapping("/exam-completion")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public CertificateResponse issueExamCompletion(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody IssueExamCompletionRequest request
    ) {
        String email = jwt.getClaimAsString("email");
        return certificateService.issueExamCompletion(tenantPrincipal.tenantId(jwt), email, request);
    }

    @PostMapping("/transfer-tc")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public CertificateResponse issueTransferCertificate(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TransferCertificateRequest request
    ) {
        return certificateService.issueTransferCertificate(
                tenantPrincipal.tenantId(jwt),
                jwt.getSubject(),
                request
        );
    }

    @PostMapping("/bonafide")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public CertificateResponse issueBonafideCertificate(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody BonafideCertificateRequest request
    ) {
        return certificateService.issueBonafideCertificate(
                tenantPrincipal.tenantId(jwt),
                jwt.getSubject(),
                request
        );
    }

    @PostMapping("/{id}/revoke")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public CertificateResponse revoke(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestParam(required = false) String reason
    ) {
        return certificateService.revoke(tenantPrincipal.tenantId(jwt), id, reason);
    }
}