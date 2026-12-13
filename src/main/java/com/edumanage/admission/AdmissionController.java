package com.edumanage.admission;

import com.edumanage.security.TenantPrincipal;
import com.edumanage.student.StudentController.StudentResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admissions")
public class AdmissionController {

    private final AdmissionService admissionService;
    private final TenantPrincipal tenantPrincipal;

    public AdmissionController(AdmissionService admissionService, TenantPrincipal tenantPrincipal) {
        this.admissionService = admissionService;
        this.tenantPrincipal = tenantPrincipal;
    }

    public record EnrollRequest(String admissionNumber) {}
    public record RejectRequest(String notes) {}

    @GetMapping
    public List<AdmissionResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return admissionService.list(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public AdmissionResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AdmissionRequest request) {
        return admissionService.create(tenantPrincipal.tenantId(jwt), request);
    }

    @PostMapping("/{id}/enroll")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public StudentResponse enroll(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody(required = false) EnrollRequest body) {
        String admNo = body != null ? body.admissionNumber() : null;
        return admissionService.enroll(tenantPrincipal.tenantId(jwt), id, admNo);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public AdmissionResponse reject(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody(required = false) RejectRequest body) {
        String notes = body != null ? body.notes() : null;
        return admissionService.reject(tenantPrincipal.tenantId(jwt), id, notes);
    }
}