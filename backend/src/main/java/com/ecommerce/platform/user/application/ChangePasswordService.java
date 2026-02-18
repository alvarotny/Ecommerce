package com.ecommerce.platform.user.application;

import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;
import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;
import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.inbound.ChangePasswordUseCase;
import com.ecommerce.platform.user.domain.port.outbound.PasswordEncoder;
import com.ecommerce.platform.user.domain.port.outbound.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ChangePasswordService implements ChangePasswordUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ChangePasswordService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessRuleViolationException("Current password is incorrect");
        }

        String newHash = passwordEncoder.encode(newPassword);
        user.changePassword(newHash);
        userRepository.save(user);
    }
}
