package com.example.moli_be.application.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.moli_be.api.dto.auth.AuthResponse;
import com.example.moli_be.api.dto.auth.LoginEmailRequest;
import com.example.moli_be.api.dto.auth.LoginPhoneRequest;
import com.example.moli_be.api.dto.auth.RegisterEmailRequest;
import com.example.moli_be.api.dto.auth.RegisterPhoneRequest;
import com.example.moli_be.application.exception.InvalidCredentialsException;
import com.example.moli_be.application.exception.UserAlreadyExistsException;
import com.example.moli_be.application.mapper.AuthMapper;
import com.example.moli_be.auth.service.JwtTokenProvider;
import com.example.moli_be.domain.entity.OtpCode;
import com.example.moli_be.domain.entity.RefreshToken;
import com.example.moli_be.domain.entity.User;
import com.example.moli_be.domain.ports.RefreshTokenRepository;
import com.example.moli_be.domain.valueobject.PasswordStrength;
import com.example.moli_be.user.entity.CustomUserDetails;
import com.example.moli_be.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OtpService otpService;
    private final AuthMapper authMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    
    @Value("${application.security.jwt.refresh-token-expiration:1209600000}") // 14 days
    private long refreshTokenExpiration;
    
    @Transactional
    public AuthResponse registerWithEmail(RegisterEmailRequest request) {
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }
        
        // Validate password strength
        PasswordStrength passwordStrength = PasswordStrength.of(request.getPassword());
        if (!passwordStrength.isValid()) {
            throw new IllegalArgumentException(passwordStrength.getErrorMessage());
        }
        
        // Create user
        User user = authMapper.toUser(request);
        user = userRepository.save(user);
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = generateRefreshToken(user);
        
        log.info("User registered with email: {}", request.getEmail());
        return authMapper.toAuthResponse(user, accessToken, refreshToken);
    }
    
    @Transactional
    public AuthResponse registerWithPhone(RegisterPhoneRequest request) {
        // Check if user already exists
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new UserAlreadyExistsException("User with phone " + request.getPhone() + " already exists");
        }
        
        // Verify OTP
        otpService.verifyOtp(request.getPhone(), request.getOtpCode(), OtpCode.OtpPurpose.SIGNUP);
        
        // Create user
        User user = authMapper.toUser(request);
        user = userRepository.save(user);
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = generateRefreshToken(user);
        
        log.info("User registered with phone: {}", request.getPhone());
        return authMapper.toAuthResponse(user, accessToken, refreshToken);
    }
    
    @Transactional
    public AuthResponse loginWithEmail(LoginEmailRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userDetails.user();
            
            // Generate tokens
            String accessToken = jwtTokenProvider.generateAccessToken(user);
            String refreshToken = generateRefreshToken(user);
            
            log.info("User logged in with email: {}", request.getEmail());
            return authMapper.toAuthResponse(user, accessToken, refreshToken);
            
        } catch (org.springframework.security.core.AuthenticationException e) {
            log.warn("Login failed for email: {}", request.getEmail());
            throw new InvalidCredentialsException("Invalid email or password");
        }
    }
    
    @Transactional
    public AuthResponse loginWithPhone(LoginPhoneRequest request) {
        // Find user by phone
        Optional<User> userOpt = userRepository.findByPhone(request.getPhone());
        if (userOpt.isEmpty()) {
            throw new InvalidCredentialsException("User not found");
        }
        
        User user = userOpt.get();
        
        // Verify OTP
        otpService.verifyOtp(request.getPhone(), request.getOtpCode(), OtpCode.OtpPurpose.LOGIN);
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = generateRefreshToken(user);
        
        log.info("User logged in with phone: {}", request.getPhone());
        return authMapper.toAuthResponse(user, accessToken, refreshToken);
    }
    
    @Transactional
    public AuthResponse refreshAccessToken(String refreshToken) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByJti(refreshToken);
        
        if (tokenOpt.isEmpty() || !tokenOpt.get().isValid()) {
            throw new InvalidCredentialsException("Invalid refresh token");
        }
        
        RefreshToken token = tokenOpt.get();
        Optional<User> userOpt = userRepository.findById(token.getUserId());
        
        if (userOpt.isEmpty()) {
            throw new InvalidCredentialsException("User not found");
        }
        
        User user = userOpt.get();
        
        // Revoke old token
        token.revoke();
        refreshTokenRepository.save(token);
        
        // Generate new tokens
        String newAccessToken = jwtTokenProvider.generateAccessToken(user);
        String newRefreshToken = generateRefreshToken(user);
        
        log.info("Tokens refreshed for user: {}", user.getId());
        return authMapper.toAuthResponse(user, newAccessToken, newRefreshToken);
    }
    
    @Transactional
    public void logout(String refreshToken) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByJti(refreshToken);
        
        if (tokenOpt.isPresent()) {
            RefreshToken token = tokenOpt.get();
            token.revoke();
            refreshTokenRepository.save(token);
            log.info("User logged out, token revoked");
        }
    }
    
    private String generateRefreshToken(User user) {
        String jti = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000);
        
        RefreshToken refreshToken = RefreshToken.builder()
                .userId(user.getId())
                .jti(jti)
                .expiresAt(expiresAt)
                .build();
        
        refreshTokenRepository.save(refreshToken);
        return jti;
    }
}
