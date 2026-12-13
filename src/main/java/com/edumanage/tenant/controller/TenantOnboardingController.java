package com.edumanage.tenant.controller;

import com.edumanage.auth.dto.AuthResponse;
import com.edumanage.tenant.dto.SchoolOnboardingRequest;
import com.edumanage.tenant.service.TenantOnboardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/onboarding")
@RequiredArgsConstructor
public class TenantOnboardingController {

    private final TenantOnboardingService onboardingService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerSchool(
            @Valid @RequestBody SchoolOnboardingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(onboardingService.registerSchool(request));
    }

    @GetMapping("/check-slug")
    public ResponseEntity checkSlug(@RequestParam String slug) {
        return ResponseEntity.ok(Map.of("available", onboardingService.isSlugAvailable(slug)));
    }
}