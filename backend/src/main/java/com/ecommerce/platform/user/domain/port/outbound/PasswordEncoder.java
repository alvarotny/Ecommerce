package com.ecommerce.platform.user.domain.port.outbound;

public interface PasswordEncoder {

    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
