package com.epam.ecommerce.controller;

import com.epam.ecommerce.dto.LoginRequest;
import com.epam.ecommerce.dto.LoginResponse;
import com.epam.ecommerce.dto.ProfileUpdateRequest;
import com.epam.ecommerce.dto.RegistrationRequest;
import com.epam.ecommerce.dto.UserProfileResponse;
import com.epam.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Validated
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User registration, profile management, and session authentication")
public class UserController {
    private static final String SESSION_TOKEN_HEADER = "X-Session-Token";

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegistrationRequest request) {
        UserProfileResponse response = UserProfileResponse.from(userService.register(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by ID")
    public UserProfileResponse get(@PathVariable @Positive Long userId) {
        return UserProfileResponse.from(userService.get(userId));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user profile")
    public UserProfileResponse update(@PathVariable @Positive Long userId,
                                      @Valid @RequestBody ProfileUpdateRequest request) {
        return UserProfileResponse.from(userService.update(userId, request));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete user account")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long userId) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and start session")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Optional<String> token = userService.login(request);
        return token
                .map(value -> ResponseEntity.ok(new LoginResponse(true, value, "Login successful")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new LoginResponse(false, null, "Invalid email or password")));
    }

    @PostMapping("/logout")
    @Operation(summary = "Invalidate an active session")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = SESSION_TOKEN_HEADER, required = false) String sessionToken) {
        return userService.logout(sessionToken)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
