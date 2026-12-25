package com.edumanage.auth;

import com.edumanage.tenant.dto.SchoolOnboardingRequest;
import com.edumanage.tenant.entity.School;
import com.edumanage.user.entity.Role;
import com.edumanage.user.entity.User;
import com.edumanage.user.repository.UserRepository;
import com.edumanage.tenant.repository.SchoolRepository;
import com.edumanage.auth.security.JwtService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long expirationMinutes;
    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(AppUserRepository users, PasswordEncoder passwordEncoder,
                          JwtEncoder jwtEncoder, @Value("${app.jwt.issuer}") String issuer,
                          @Value("${app.jwt.expiration-minutes}") long expirationMinutes, SchoolRepository schoolRepository, UserRepository userRepository, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.expirationMinutes = expirationMinutes;
        this.schoolRepository = schoolRepository;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record LoginResponse(
            String accessToken,
            String tokenType,
            long expiresIn,
            String fullName,
            String role,
            String schoolName
    ) {}

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // 1. Check AppUserRepository (public.app_users) first
        var appUserOpt = users.findByEmailIgnoreCaseAndActiveTrue(email);
        if (appUserOpt.isPresent()) {
            AppUser appUser = appUserOpt.get();
            if (!passwordEncoder.matches(request.password(), appUser.getPasswordHash())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
            }
            if (appUser.getTenantId() != null) {
                schoolRepository.findById(appUser.getTenantId()).ifPresent(school -> {
                    if ("SUSPENDED".equalsIgnoreCase(school.getSubscriptionStatus())) {
                        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "School access is suspended");
                    }
                });
            }

            Instant now = Instant.now();
            Instant expires = now.plus(expirationMinutes, ChronoUnit.MINUTES);
            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .issuer(issuer)
                    .issuedAt(now)
                    .expiresAt(expires)
                    .subject(appUser.getId().toString())
                    .claim("tenant_id", appUser.getTenantId() != null ? appUser.getTenantId().toString() : null)
                    .claim("role", appUser.getRole())
                    .claim("email", appUser.getEmail())
                    .build();
            String token = jwtEncoder.encode(
                    JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
            ).getTokenValue();
            String schoolName = appUser.getTenantId() != null
                    ? schoolRepository.findById(appUser.getTenantId())
                    .map(School::getName)
                    .orElse(null)
                    : null;
            return new LoginResponse(token, "Bearer", expirationMinutes * 60, appUser.getFullName(), appUser.getRole(),schoolName);
        }

        // 2. Fallback to UserRepository (public.users) where registerSchool saves new school admins
        User schoolUser = userRepository.findByEmailIgnoreCase(email)
                .filter(User::isActive)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (schoolUser.getSchoolId() != null) {
            School school = schoolRepository.findById(schoolUser.getSchoolId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
            if ("SUSPENDED".equalsIgnoreCase(school.getSubscriptionStatus())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "School access is suspended");
            }
        }

        Instant now = Instant.now();
        Instant expires = now.plus(expirationMinutes, ChronoUnit.MINUTES);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(expires)
                .subject(schoolUser.getId().toString())
                .claim("tenant_id", schoolUser.getSchoolId() != null ? schoolUser.getSchoolId().toString() : null)
                .claim("role", schoolUser.getRole().name())
                .claim("email", schoolUser.getEmail())
                .build();
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
        ).getTokenValue();

        String schoolName = schoolUser.getSchoolId() != null
                ? schoolRepository.findById(schoolUser.getSchoolId())
                .map(School::getName)
                .orElse(null)
                : null;

        return new LoginResponse(
                token,
                "Bearer",
                expirationMinutes * 60,
                schoolUser.getFullName(),
                schoolUser.getRole().name(),
                schoolName
        );
    }
    public record AuthResponse(
            String accessToken,
            String tokenType,
            String fullName,
            String role,
            String schoolId,
            String schoolSlug
    ) {}
    @PostMapping("/register-school")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AuthResponse registerSchool(@Valid @RequestBody SchoolOnboardingRequest request) {
        String normalizedSlug = request.slug().trim().toLowerCase();
        String normalizedAdminEmail = request.adminEmail().trim().toLowerCase();

        if (schoolRepository.existsBySlug(normalizedSlug)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "School slug is already taken");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedAdminEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Administrator email is already registered");
        }

        // 1. Save School
        School school = new School();
        school.setName(request.schoolName().trim());
        school.setSlug(normalizedSlug);
        school.setContactEmail(normalizedAdminEmail);
        school.setContactPhone(
                StringUtils.hasText(request.contactPhone()) ? request.contactPhone().trim() : null
        );
        if (StringUtils.hasText(request.subscriptionPlan())) {
            school.setSubscriptionPlan(request.subscriptionPlan().trim());
        }
        School savedSchool = schoolRepository.save(school);

        // 2. Save Admin User linked via schoolId
        User admin = new User();
        admin.setSchoolId(savedSchool.getId());
        admin.setFullName(request.adminFullName().trim());
        admin.setEmail(normalizedAdminEmail);
        admin.setPasswordHash(passwordEncoder.encode(request.adminPassword()));
        admin.setRole(Role.SCHOOL_ADMIN); // Check your Role enum constant name
        admin.setActive(true);
        User savedAdmin = userRepository.save(admin);

        // 3. Issue JWT token
        String token = jwtService.generateToken(savedAdmin, savedSchool);

        return new AuthResponse(
                token,
                "Bearer",
                savedAdmin.getFullName(),
                savedAdmin.getRole().name(),
                savedSchool.getId().toString(),
                savedSchool.getSlug()
        );
    }
}