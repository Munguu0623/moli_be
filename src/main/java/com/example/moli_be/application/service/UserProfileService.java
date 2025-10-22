package com.example.moli_be.application.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.moli_be.api.dto.user.UpdateProfileRequest;
import com.example.moli_be.api.dto.user.UserProfileResponse;
import com.example.moli_be.application.mapper.UserMapper;
import com.example.moli_be.domain.entity.User;
import com.example.moli_be.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    
    public UserProfileResponse getProfile(UUID userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        
        User user = userOpt.get();
        log.info("Profile retrieved for user: {}", userId);
        return userMapper.toUserProfileResponse(user);
    }
    
    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        
        User user = userOpt.get();
        userMapper.updateUserFromRequest(user, request);
        user = userRepository.save(user);
        
        log.info("Profile updated for user: {}", userId);
        return userMapper.toUserProfileResponse(user);
    }
}
