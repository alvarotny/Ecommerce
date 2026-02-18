package com.ecommerce.platform.user.application;

import com.ecommerce.platform.user.domain.exception.EmailAlreadyExistsException;
import com.ecommerce.platform.user.domain.model.User;
import com.ecommerce.platform.user.domain.port.inbound.RegisterUserUseCase;
import com.ecommerce.platform.user.domain.port.outbound.PasswordEncoder;
import com.ecommerce.platform.user.domain.port.outbound.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(String email, String password, String firstName, String lastName) {
        validateEmailNotTaken(email);
        String hashedPassword = passwordEncoder.encode(password);
        User newUser = User.createCustomer(email, hashedPassword, firstName, lastName);
        return userRepository.save(newUser);
    }

    private void validateEmailNotTaken(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }
    }
}
