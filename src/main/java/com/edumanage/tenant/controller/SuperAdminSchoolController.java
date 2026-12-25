package com.edumanage.tenant.controller;

import com.edumanage.common.exception.AccessDeniedDomainException;
import com.edumanage.tenant.entity.School;
import com.edumanage.tenant.repository.SchoolRepository;
import com.edumanage.tenant.service.TenantOnboardingService;
import com.edumanage.auth.AuthService;
import java.util.List;
import java.util.UUID;

import com.edumanage.user.dto.CreateSchoolUserRequest;
import com.edumanage.user.dto.UserResponse;
import com.edumanage.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/schools")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminSchoolController {

    private final SchoolRepository schoolRepository;
    private final TenantOnboardingService tenantOnboardingService;
    private final AuthService authService;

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
    @PostMapping("/users")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createSchoolUser(
            @Valid @RequestBody CreateSchoolUserRequest request,
            Authentication authentication
    ) {
        UUID schoolId = extractSchoolId(authentication);
        User created = authService.registerUserBySchoolAdmin(
                schoolId,
                request.fullName(),
                request.email(),
                request.password(),
                request.role()
        );
        return UserResponse.from(created);
    }
    private UUID extractSchoolId(Authentication authentication) {
        if (authentication == null) {
            throw new AccessDeniedDomainException("Authentication is required");
        }

        // 1. If using Spring Security OAuth2 Resource Server (Jwt)
        if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
            Object claim = jwt.getClaims().get("schoolId");
            if (claim != null) {
                return UUID.fromString(claim.toString());
            }
        }

        // 2. If your custom JWT filter puts schoolId in authentication.getDetails()
        if (authentication.getDetails() instanceof java.util.Map<?, ?> details) {
            Object schoolId = details.get("schoolId");
            if (schoolId != null) {
                return UUID.fromString(schoolId.toString());
            }
        }

        throw new AccessDeniedDomainException("Unable to resolve schoolId from authentication");
    }
}