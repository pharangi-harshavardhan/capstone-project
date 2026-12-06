package com.epam.ecommerce.dto;

import java.time.Instant;
import java.util.Map;

public record ApiError(Instant timestamp, int status, String error, String message,
                       String path, Map<String, String> details) {
    public ApiError {
        details = details == null ? Map.of() : Map.copyOf(details);
    }
}
