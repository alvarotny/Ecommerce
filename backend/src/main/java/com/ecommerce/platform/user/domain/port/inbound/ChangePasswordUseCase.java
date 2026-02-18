package com.ecommerce.platform.user.domain.port.inbound;

import java.util.UUID;

public interface ChangePasswordUseCase {

    void changePassword(UUID userId, String currentPassword, String newPassword);
}
