package com.ms.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Current user information from JWT token")
public record CurrentUserDTO(
        @Schema(description = "User ID", example = "1")
        Long userId,
        
        @Schema(description = "User email", example = "user@example.com")
        String email,
        
        @Schema(description = "User role", example = "USER")
        String role,
        
        @Schema(description = "Is user an admin", example = "false")
        boolean isAdmin
) {
    public static CurrentUserDTO of(Long userId, String email, String role) {
        return new CurrentUserDTO(userId, email, role, "ADMIN".equals(role));
    }
}

