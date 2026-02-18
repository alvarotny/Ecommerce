package com.ecommerce.platform.user.application;

import com.ecommerce.platform.shared.domain.exception.ResourceNotFoundException;
import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.inbound.UpdateUserProfileUseCase;
import com.ecommerce.platform.user.domain.port.outbound.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UpdateUserProfileService implements UpdateUserProfileUseCase {

    private final UserRepository userRepository;

    public UpdateUserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User updateProfile(UUID userId, String firstName, String lastName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));

        user.updateProfile(firstName, lastName);
        return userRepository.save(user);
    }
}
