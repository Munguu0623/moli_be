package com.example.moli_be.api.dto.user;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    
    private UUID id;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String locale;
    private String avatarUrl;
    private String tosVersion;
    private LocalDateTime tosAcceptedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
