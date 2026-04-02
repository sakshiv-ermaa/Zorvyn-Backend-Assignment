package com.finance.backend.dto.response;

import com.finance.backend.entity.User;
import com.finance.backend.enums.Role;
import lombok.Builder;
import lombok.Data;

// ============================================================
// Auth Response
// ============================================================
@Data
@Builder
public class AuthResponse {
    private String token;
    private String tokenType;
    private String email;
    private String name;
    private Role role;

    public static AuthResponse of(String token, User user) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .build();
    }
}
