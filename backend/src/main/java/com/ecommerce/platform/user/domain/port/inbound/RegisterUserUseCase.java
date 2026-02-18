package com.ecommerce.platform.user.domain.port.inbound;

import com.ecommerce.platform.user.domain.model.User;

public interface RegisterUserUseCase {

    User register(String email, String password, String firstName, String lastName);
}
