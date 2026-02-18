package com.ecommerce.platform.user.infrastructure.adapter.outbound.security;

import org.springframework.stereotype.Component;

@Component
public class BcryptPasswordEncoderAdapter implements com.ecommerce.platform.user.domain.port.outbound.PasswordEncoder {

    private final org.springframework.security.crypto.password.PasswordEncoder springEncoder;

    public BcryptPasswordEncoderAdapter(org.springframework.security.crypto.password.PasswordEncoder springEncoder) {
        this.springEncoder = springEncoder;
    }

    @Override
    public String encode(String rawPassword) {
        return springEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return springEncoder.matches(rawPassword, encodedPassword);
    }
}
