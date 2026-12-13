package com.edumanage.auth.dto;

import java.util.UUID;

public record AuthResponse(
        String token,
        String email,
        String fullName,
        String role,
        UUID schoolId,
        String schoolName,
        String schoolSlug
) {}