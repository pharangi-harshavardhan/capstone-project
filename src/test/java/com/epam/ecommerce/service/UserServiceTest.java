package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.LoginRequest;
import com.epam.ecommerce.dto.RegistrationRequest;
import com.epam.ecommerce.exception.ConflictException;
import com.epam.ecommerce.factory.UserFactory;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private CartRepository cartRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserFactory userFactory;
    @Mock private UserSessionService userSessionService;
    @InjectMocks private UserService userService;

    @Test
    void rejectsAnAlreadyRegisteredEmail() {
        when(userRepository.existsByEmailIgnoreCase("alex@example.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> userService.register(
                new RegistrationRequest("Alex", "alex@example.com", "password123", null)));
        verifyNoInteractions(userFactory);
    }

    @Test
    void loginCreatesASessionAfterPasswordVerification() {
        UserAccount existing = new UserAccount(1L, "Alex", "alex@example.com", "bcrypt-hash", null);
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("password123", "bcrypt-hash")).thenReturn(true);
        when(userSessionService.startSession(1L)).thenReturn("session-token");

        assertEquals(Optional.of("session-token"),
                userService.login(new LoginRequest("alex@example.com", "password123")));
    }

    @Test
    void deletingAUserAlsoEndsTheirSessionsAndRemovesTheirCart() {
        UserAccount existing = new UserAccount(1L, "Alex", "alex@example.com", "hash", null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.delete(1L);

        verify(userSessionService).endAllSessions(1L);
        verify(cartRepository).deleteByUserId(1L);
        verify(userRepository).delete(existing);
    }
}
