package com.edumanage.academic.controller;

import com.edumanage.academic.dto.*;
import com.edumanage.academic.service.AcademicStructureService;
import com.edumanage.security.TenantPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/academic")
@RequiredArgsConstructor
public class AcademicStructureController {

    private final AcademicStructureService service;
    private final TenantPrincipal tenantPrincipal;

    @GetMapping("/years")
    public ResponseEntity<List<AcademicYearResponse>> listYears(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.listAcademicYears(tenantPrincipal.tenantId(jwt)));
    }

    @PostMapping("/years")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<AcademicYearResponse> createYear(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateAcademicYearRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createAcademicYear(tenantPrincipal.tenantId(jwt), request));
    }

    @PatchMapping("/years/{yearId}/set-current")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<AcademicYearResponse> setCurrentYear(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID yearId) {
        return ResponseEntity.ok(service.markCurrentYear(tenantPrincipal.tenantId(jwt), yearId));
    }

    @GetMapping("/classes")
    public ResponseEntity<List<ClassResponse>> listClasses(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam UUID academicYearId) {
        return ResponseEntity.ok(service.listClasses(tenantPrincipal.tenantId(jwt), academicYearId));
    }

    @PostMapping("/classes")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ClassResponse> createClass(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateClassRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createClass(tenantPrincipal.tenantId(jwt), request));
    }

    @GetMapping("/sections")
    public ResponseEntity<List<SectionResponse>> listSections(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam UUID classId) {
        return ResponseEntity.ok(service.listSections(tenantPrincipal.tenantId(jwt), classId));
    }

    @PostMapping("/sections")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<SectionResponse> createSection(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateSectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createSection(tenantPrincipal.tenantId(jwt), request));
    }
}