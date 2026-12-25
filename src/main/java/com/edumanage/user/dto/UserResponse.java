package com.edumanage.user.dto;

import com.edumanage.user.entity.Role;
import com.edumanage.user.entity.User;
import java.util.UUID;

public record UserResponse(
        UUID id,
        UUID schoolId,
        String fullName,
        String email,
        Role role,
        boolean active
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getSchoolId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive()
        );
    }
}