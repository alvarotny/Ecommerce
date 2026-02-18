package com.ecommerce.platform.user.domain.port.inbound;

import com.ecommerce.platform.user.domain.model.User;

import java.util.UUID;

public interface UpdateUserProfileUseCase {

    User updateProfile(UUID userId, String firstName, String lastName);
}
