package com.epam.ecommerce.dto;

public record LoginResponse(boolean authenticated, String sessionToken, String message) {
}
