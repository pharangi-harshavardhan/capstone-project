package com.epam.ecommerce.service;

import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Keeps the small learning project's login sessions in memory. */
@Service
public class UserSessionService {
    private final ConcurrentMap<String, Long> userIdsByToken = new ConcurrentHashMap<>();

    public String startSession(Long userId) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("User ID must be positive");
        }

        String token = UUID.randomUUID().toString();
        userIdsByToken.put(token, userId);
        return token;
    }

    public boolean endSession(String token) {
        return token != null && userIdsByToken.remove(token) != null;
    }

    public void endAllSessions(Long userId) {
        // Removing sessions on account deletion prevents orphaned sessions from remaining active.
        userIdsByToken.entrySet().removeIf(session -> session.getValue().equals(userId));
    }

    public boolean isActive(String token) {
        return token != null && userIdsByToken.containsKey(token);
    }
}
