package com.epam.ecommerce.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserSessionServiceTest {
    private final UserSessionService sessionService = new UserSessionService();

    @Test
    void createsAndInvalidatesASession() {
        String token = sessionService.startSession(5L);

        assertTrue(sessionService.isActive(token));
        assertTrue(sessionService.endSession(token));
        assertFalse(sessionService.isActive(token));
    }

    @Test
    void removesEverySessionWhenAUserIsDeleted() {
        String firstToken = sessionService.startSession(5L);
        String secondToken = sessionService.startSession(5L);
        String otherUsersToken = sessionService.startSession(6L);

        sessionService.endAllSessions(5L);

        assertFalse(sessionService.isActive(firstToken));
        assertFalse(sessionService.isActive(secondToken));
        assertTrue(sessionService.isActive(otherUsersToken));
    }

    @Test
    void rejectsInvalidUserIds() {
        assertThrows(IllegalArgumentException.class, () -> sessionService.startSession(0L));
    }
}
