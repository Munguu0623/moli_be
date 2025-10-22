package com.example.moli_be.api.dto.auth;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
    private UserInfo user;
    private String accessToken;
    private String refreshToken;
    private Boolean requiresProfileSetup;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private UUID id;
        private String fullName;
        private String email;
        private String phone;
        private String role;
        private String locale;
        private String avatarUrl;
    }
}
