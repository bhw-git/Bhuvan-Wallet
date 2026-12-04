package com.payvault.wallet.user.dto;

import com.payvault.wallet.user.entity.AppUser;
import com.payvault.wallet.user.enums.UserRole;
import com.payvault.wallet.user.enums.UserStatus;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String displayName,
        UserRole role,
        UserStatus status,
        Instant createdAt
) {
    public static UserResponse from(AppUser user){
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
