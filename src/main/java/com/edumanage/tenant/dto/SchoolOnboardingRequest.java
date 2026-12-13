package com.edumanage.tenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SchoolOnboardingRequest(
        @NotBlank(message = "School name is required")
        @Size(min = 3, max = 150)
        String schoolName,

        @NotBlank(message = "School slug is required")
        @Pattern(regexp = "^[a-z0-9-]+$", message = "Slug must contain lowercase letters, numbers, and hyphens only")
        @Size(min = 3, max = 60)
        String slug,

        @NotBlank(message = "Admin full name is required")
        String adminFullName,

        @NotBlank(message = "Admin email is required")
        @Email(message = "Invalid email format")
        String adminEmail,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String adminPassword,

        String contactPhone,
        String subscriptionPlan
) {}