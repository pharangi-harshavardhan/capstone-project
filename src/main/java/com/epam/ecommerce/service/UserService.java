package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.LoginRequest;
import com.epam.ecommerce.dto.ProfileUpdateRequest;
import com.epam.ecommerce.dto.RegistrationRequest;
import com.epam.ecommerce.exception.ConflictException;
import com.epam.ecommerce.exception.NotFoundException;
import com.epam.ecommerce.factory.UserFactory;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserFactory userFactory;
    private final UserSessionService userSessionService;

    public UserService(UserRepository userRepository,
                       CartRepository cartRepository,
                       PasswordEncoder passwordEncoder,
                       UserFactory userFactory,
                       UserSessionService userSessionService) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
        this.userFactory = userFactory;
        this.userSessionService = userSessionService;
    }

    @Transactional
    public UserAccount register(RegistrationRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new ConflictException("Email is already registered");
        }
        return userRepository.save(userFactory.create(request));
    }

    public UserAccount get(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Transactional
    public UserAccount update(Long id, ProfileUpdateRequest request) {
        UserAccount user = get(id);
        user.updateProfile(request.name(), request.phone());
        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        UserAccount user = get(id);
        cartRepository.deleteByUserId(id);
        userRepository.delete(user);
        userSessionService.endAllSessions(id);
    }

    public Optional<String> login(LoginRequest request) {
        return userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(user -> passwordEncoder.matches(request.password(), user.passwordHash()))
                .map(user -> userSessionService.startSession(user.id()));
    }

    public boolean logout(String sessionToken) {
        return userSessionService.endSession(sessionToken);
    }
}
