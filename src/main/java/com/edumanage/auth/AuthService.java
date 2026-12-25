package com.edumanage.auth;

import com.edumanage.common.exception.AccessDeniedDomainException;
import com.edumanage.common.exception.DuplicateResourceException;
import com.edumanage.common.exception.InvalidCredentialsException;
import com.edumanage.common.exception.SubscriptionQuotaExceededException;
import com.edumanage.tenant.entity.School;
import com.edumanage.tenant.repository.SchoolRepository;
import com.edumanage.user.entity.Role;
import com.edumanage.user.entity.User;
import com.edumanage.user.repository.UserRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Map<String, Integer> PLAN_USER_LIMITS = Map.of(
            "STARTER", 15,
            "BASIC", 50,
            "PRO", 200,
            "ENTERPRISE", 2000
    );

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            SchoolRepository schoolRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.schoolRepository = schoolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public User authenticate(String rawEmail, String rawPassword) {
        String email = rawEmail.trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .filter(User::isActive)
                .filter(u -> passwordEncoder.matches(rawPassword, u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        if (user.getSchoolId() != null) {
            School school = schoolRepository.findById(user.getSchoolId())
                    .orElseThrow(InvalidCredentialsException::new);
            if ("SUSPENDED".equalsIgnoreCase(school.getSubscriptionStatus())) {
                throw new AccessDeniedDomainException("School subscription is suspended");
            }
        }
        return user;
    }

    @Transactional
    public User registerUserBySchoolAdmin(
            UUID adminSchoolId,
            String fullName,
            String rawEmail,
            String rawPassword,
            Role requestedRole
    ) {
        if (adminSchoolId == null) {
            throw new AccessDeniedDomainException("School context is required");
        }
        if (requestedRole == Role.SUPER_ADMIN) {
            throw new AccessDeniedDomainException("School admin cannot assign SUPER_ADMIN role");
        }

        School school = schoolRepository.findById(adminSchoolId)
                .orElseThrow(() -> new AccessDeniedDomainException("School not found"));
        if ("SUSPENDED".equalsIgnoreCase(school.getSubscriptionStatus())) {
            throw new AccessDeniedDomainException("Cannot add users while school subscription is suspended");
        }

        String email = rawEmail.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }

        int maxUsers = resolveMaxUsers(school.getSubscriptionPlan());
        long currentUsers = userRepository.countBySchoolId(adminSchoolId);
        if (currentUsers >= maxUsers) {
            throw new SubscriptionQuotaExceededException(
                    "User limit (" + maxUsers + ") reached for plan " + school.getSubscriptionPlan()
            );
        }

        User user = new User();
        user.setSchoolId(adminSchoolId);
        user.setFullName(fullName.trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(requestedRole);
        user.setActive(true);
        return userRepository.save(user);
    }

    private int resolveMaxUsers(String plan) {
        if (plan == null || plan.isBlank()) {
            return PLAN_USER_LIMITS.get("STARTER");
        }
        return PLAN_USER_LIMITS.getOrDefault(plan.trim().toUpperCase(), PLAN_USER_LIMITS.get("STARTER"));
    }

    @Transactional(readOnly = true)
    public Optional<School> findSchoolById(UUID schoolId) {
        if (schoolId == null) {
            return Optional.empty();
        }
        return schoolRepository.findById(schoolId);
    }
}