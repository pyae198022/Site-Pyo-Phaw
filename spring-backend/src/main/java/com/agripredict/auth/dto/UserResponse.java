package com.agripredict.auth.dto;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Safe public representation of a user. Never exposes the password hash or any
 * other internal/entity state.
 */
public record UserResponse(
        UUID id,
        String phone,
        String email,
        UserRole role,
        UserStatus status,
        Instant createdAt
) {

    public UserResponse(UUID id, String email, UserRole role, UserStatus status, Instant createdAt) {
        this(id, null, email, role, status, createdAt);
    }

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getPhoneNumber(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
