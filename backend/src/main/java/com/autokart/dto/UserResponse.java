package com.autokart.dto;

import com.autokart.entity.User;

public record UserResponse(
        Long id,
        String name,
        String email,
        String role,
        String pno,
        String city,
        String address
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name().toLowerCase(),
                user.getPno(),
                user.getCity(),
                user.getAddress()
        );
    }
}
