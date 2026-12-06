package com.epam.ecommerce.controller;

import com.epam.ecommerce.exception.GlobalExceptionHandler;
import com.epam.ecommerce.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private UserService userService;

    @Test
    void loginReturnsASessionTokenWhenCredentialsAreValid() throws Exception {
        when(userService.login(any())).thenReturn(Optional.of("session-token"));

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"alex@example.com","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.sessionToken").value("session-token"));
    }

    @Test
    void loginReturnsUnauthorizedForInvalidCredentials() throws Exception {
        when(userService.login(any())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"alex@example.com","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.sessionToken").value(nullValue()));
    }

    @Test
    void logoutInvalidatesTheSuppliedSessionToken() throws Exception {
        when(userService.logout("session-token")).thenReturn(true);

        mockMvc.perform(post("/api/users/logout").header("X-Session-Token", "session-token"))
                .andExpect(status().isNoContent());

        verify(userService).logout("session-token");
    }

    @Test
    void logoutRejectsAnUnknownSessionToken() throws Exception {
        when(userService.logout("unknown-token")).thenReturn(false);

        mockMvc.perform(post("/api/users/logout").header("X-Session-Token", "unknown-token"))
                .andExpect(status().isUnauthorized());
    }
}
