package com.example.moli_be.api.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.moli_be.api.dto.user.UpdateProfileRequest;
import com.example.moli_be.api.dto.user.UserProfileResponse;
import com.example.moli_be.application.service.UserProfileService;
import com.example.moli_be.common.dto.ResponseDTO;
import com.example.moli_be.user.entity.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "User profile management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    
    private final UserProfileService userProfileService;
    
    @GetMapping
    @Operation(summary = "Get profile", description = "Get current user profile")
    public ResponseEntity<ResponseDTO<UserProfileResponse>> getProfile(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        UUID userId = userDetails.user().getId();
        UserProfileResponse response = userProfileService.getProfile(userId);
        return ResponseEntity.ok(ResponseDTO.success(response, "Profile retrieved successfully"));
    }
    
    @PatchMapping
    @Operation(summary = "Update profile", description = "Update current user profile")
    public ResponseEntity<ResponseDTO<UserProfileResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        UUID userId = userDetails.user().getId();
        UserProfileResponse response = userProfileService.updateProfile(userId, request);
        return ResponseEntity.ok(ResponseDTO.success(response, "Profile updated successfully"));
    }
}
