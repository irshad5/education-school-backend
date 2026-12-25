package com.edumanage.tenant.service;

import com.edumanage.auth.dto.AuthResponse;
import com.edumanage.auth.security.JwtService;
import com.edumanage.tenant.dto.SchoolOnboardingRequest;
import com.edumanage.tenant.entity.School;
import com.edumanage.tenant.repository.SchoolRepository;
import com.edumanage.user.entity.Role;
import com.edumanage.user.entity.User;
import com.edumanage.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantOnboardingService {

    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public AuthResponse registerSchool(SchoolOnboardingRequest request) {
        String normalizedSlug = request.slug().trim().toLowerCase();
        String normalizedEmail = request.adminEmail().trim().toLowerCase();

        if (schoolRepository.existsBySlug(normalizedSlug)) {
            throw new IllegalArgumentException("School URL identifier is already taken.");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        School school = new School();
        school.setName(request.schoolName().trim());
        school.setSlug(normalizedSlug);
        school.setContactEmail(normalizedEmail);
        school.setContactPhone(request.contactPhone() != null ? request.contactPhone().trim() : null);
        school.setSubscriptionPlan(
                (request.subscriptionPlan() != null && !request.subscriptionPlan().isBlank())
                        ? request.subscriptionPlan().trim().toUpperCase()
                        : "TRIAL"
        );
        school.setSubscriptionStatus("ACTIVE");
        school.setOnboardingCompleted(false);
        School savedSchool = schoolRepository.save(school);
        // Immediately after: School savedSchool = schoolRepository.save(school);
        String code = savedSchool.getSlug().trim().toUpperCase().replace('-', '_');
        String status = savedSchool.getSubscriptionStatus() != null && !savedSchool.getSubscriptionStatus().isBlank()
                ? savedSchool.getSubscriptionStatus().trim().toUpperCase()
                : "ACTIVE";

        jdbcTemplate.update(
                """
                INSERT INTO tenants (id, name, code, status, slug, contact_email, contact_phone)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO NOTHING
                """,
                savedSchool.getId(),
                savedSchool.getName(),
                code,
                status,
                savedSchool.getSlug(),
                savedSchool.getContactEmail(),
                savedSchool.getContactPhone()
        );

        User adminUser = new User();
        adminUser.setSchoolId(savedSchool.getId());
        adminUser.setFullName(request.adminFullName().trim());
        adminUser.setEmail(normalizedEmail);
        adminUser.setPasswordHash(passwordEncoder.encode(request.adminPassword()));
        adminUser.setRole(Role.SCHOOL_ADMIN);
        adminUser.setActive(true);
        User savedUser = userRepository.save(adminUser);

        String token = jwtService.generateToken(savedUser, savedSchool);
        return new AuthResponse(
                token,
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getRole().name(),
                savedSchool.getId(),
                savedSchool.getName(),
                savedSchool.getSlug()
        );
    }

    @Transactional(readOnly = true)
    public boolean isSlugAvailable(String slug) {
        if (slug == null || slug.isBlank()) {
            return false;
        }
        return !schoolRepository.existsBySlug(slug.trim().toLowerCase());
    }

    @Transactional
    public School updateSchoolAccess(UUID schoolId, boolean enabled) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new IllegalArgumentException("School not found: " + schoolId));
        String nextStatus = enabled ? "ACTIVE" : "SUSPENDED";
        //school.setSubscriptionStatus(enabled ? "ACTIVE" : "SUSPENDED");
        school.setSubscriptionStatus(nextStatus);
        School updated = schoolRepository.save(school);
        jdbcTemplate.update(
                "UPDATE tenants SET status = ? WHERE id = ?",
                nextStatus,
                schoolId
        );
        return updated;
    }
}