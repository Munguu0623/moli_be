package com.example.moli_be.application.mapper;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.moli_be.api.dto.auth.AuthResponse;
import com.example.moli_be.api.dto.auth.RegisterEmailRequest;
import com.example.moli_be.api.dto.auth.RegisterPhoneRequest;
import com.example.moli_be.domain.entity.User;

@Component
public class AuthMapper {
    
    private final PasswordEncoder passwordEncoder;
    
    public AuthMapper(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    public User toUser(RegisterEmailRequest request) {
        return User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordDigest(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.STUDENT) // Default role
                .locale(request.getLocale() != null ? request.getLocale() : "mn")
                .tosVersion("1.0") // Default TOS version
                .tosAcceptedAt(request.getAcceptTos() ? LocalDateTime.now() : null)
                .isActive(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
    }
    
    public User toUser(RegisterPhoneRequest request) {
        return User.builder()
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(User.Role.STUDENT) // Default role
                .locale(request.getLocale() != null ? request.getLocale() : "mn")
                .tosVersion("1.0") // Default TOS version
                .tosAcceptedAt(request.getAcceptTos() ? LocalDateTime.now() : null)
                .isActive(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
    }
    
    public AuthResponse.UserInfo toUserInfo(User user) {
        return AuthResponse.UserInfo.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .locale(user.getLocale())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }
    
    public AuthResponse toAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .user(toUserInfo(user))
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .requiresProfileSetup(isProfileIncomplete(user))
                .build();
    }
    
    private boolean isProfileIncomplete(User user) {
        // Check if profile setup is required
        return user.getAvatarUrl() == null || 
               user.getFullName() == null || 
               user.getFullName().trim().isEmpty();
    }
}
