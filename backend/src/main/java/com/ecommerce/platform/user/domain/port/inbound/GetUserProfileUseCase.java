package com.ecommerce.platform.user.domain.port.inbound;

import com.ecommerce.platform.user.domain.model.User;

import java.util.UUID;

public interface GetUserProfileUseCase {

    User getById(UUID userId);
}
