package com.epam.ecommerce.dto;

import com.epam.ecommerce.model.UserAccount;

public record UserProfileResponse(Long id, String name, String email, String phone) {
    public static UserProfileResponse from(UserAccount user) {
        return new UserProfileResponse(user.id(), user.name(), user.email(), user.phone());
    }
}
