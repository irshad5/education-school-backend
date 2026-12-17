package com.edumanage.tenant.controller;

import com.edumanage.tenant.entity.School;
import com.edumanage.tenant.repository.SchoolRepository;
import com.edumanage.tenant.service.TenantOnboardingService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/schools")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminSchoolController {

    private final SchoolRepository schoolRepository;
    private final TenantOnboardingService tenantOnboardingService;

    @GetMapping
    public ResponseEntity<List<School>> getAllSchools() {
        return ResponseEntity.ok(schoolRepository.findAll());
    }

    @PatchMapping("/{schoolId}/access")
    public ResponseEntity<School> updateSchoolAccess(
            @PathVariable UUID schoolId,
            @RequestParam boolean enabled
    ) {
        return ResponseEntity.ok(tenantOnboardingService.updateSchoolAccess(schoolId, enabled));
    }
}