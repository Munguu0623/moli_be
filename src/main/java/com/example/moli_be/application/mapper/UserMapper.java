package com.example.moli_be.application.mapper;

import org.springframework.stereotype.Component;

import com.example.moli_be.api.dto.user.UpdateProfileRequest;
import com.example.moli_be.api.dto.user.UserProfileResponse;
import com.example.moli_be.domain.entity.User;

@Component
public class UserMapper {
    
    public UserProfileResponse toUserProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .locale(user.getLocale())
                .avatarUrl(user.getAvatarUrl())
                .tosVersion(user.getTosVersion())
                .tosAcceptedAt(user.getTosAcceptedAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
    
    public void updateUserFromRequest(User user, UpdateProfileRequest request) {
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getLocale() != null) {
            user.setLocale(request.getLocale());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
    }
}
