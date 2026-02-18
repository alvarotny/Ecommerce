package com.ecommerce.platform.user.infrastructure.adapter.inbound.web.dto;

import com.ecommerce.platform.user.domain.model.User;

import java.time.LocalDateTime;

public record UserProfileResponse(
        String userId,
        String email,
        String firstName,
        String lastName,
        String role,
        LocalDateTime createdAt
) {

    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId().toString(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().name(),
                user.getCreatedAt()
        );
    }
}
