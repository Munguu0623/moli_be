package com.example.moli_be.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.moli_be.api.dto.auth.AuthResponse;
import com.example.moli_be.api.dto.auth.ForgotPasswordRequest;
import com.example.moli_be.api.dto.auth.LoginEmailRequest;
import com.example.moli_be.api.dto.auth.LoginPhoneRequest;
import com.example.moli_be.api.dto.auth.LogoutRequest;
import com.example.moli_be.api.dto.auth.RefreshTokenRequest;
import com.example.moli_be.api.dto.auth.RegisterEmailRequest;
import com.example.moli_be.api.dto.auth.RegisterPhoneRequest;
import com.example.moli_be.api.dto.auth.ResetPasswordRequest;
import com.example.moli_be.application.service.AuthService;
import com.example.moli_be.application.service.OtpService;
import com.example.moli_be.application.service.PasswordResetService;
import com.example.moli_be.common.dto.ResponseDTO;
import com.example.moli_be.domain.entity.OtpCode;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
public class AuthController {
    
    private final AuthService authService;
    private final OtpService otpService;
    private final PasswordResetService passwordResetService;
    
    @PostMapping("/register")
    @Operation(summary = "Register with email", description = "Register a new user with email and password")
    public ResponseEntity<ResponseDTO<AuthResponse>> registerWithEmail(@Valid @RequestBody RegisterEmailRequest request) {
        AuthResponse response = authService.registerWithEmail(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseDTO.success(response, "User registered successfully"));
    }
    
    @PostMapping("/register/phone")
    @Operation(summary = "Register with phone", description = "Register a new user with phone and OTP")
    public ResponseEntity<ResponseDTO<AuthResponse>> registerWithPhone(@Valid @RequestBody RegisterPhoneRequest request) {
        AuthResponse response = authService.registerWithPhone(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseDTO.success(response, "User registered successfully"));
    }
    
    @PostMapping("/login")
    @Operation(summary = "Login with email", description = "Login with email and password")
    public ResponseEntity<ResponseDTO<AuthResponse>> loginWithEmail(@Valid @RequestBody LoginEmailRequest request) {
        AuthResponse response = authService.loginWithEmail(request);
        return ResponseEntity.ok(ResponseDTO.success(response, "Login successful"));
    }
    
    @PostMapping("/login/phone")
    @Operation(summary = "Login with phone", description = "Login with phone and OTP")
    public ResponseEntity<ResponseDTO<AuthResponse>> loginWithPhone(@Valid @RequestBody LoginPhoneRequest request) {
        AuthResponse response = authService.loginWithPhone(request);
        return ResponseEntity.ok(ResponseDTO.success(response, "Login successful"));
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Refresh access token using refresh token")
    public ResponseEntity<ResponseDTO<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(ResponseDTO.success(response, "Token refreshed successfully"));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Logout and revoke refresh token")
    public ResponseEntity<ResponseDTO<Void>> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.ok(ResponseDTO.success(null, "Logout successful"));
    }
    
    @PostMapping("/forgot")
    @Operation(summary = "Forgot password", description = "Initiate password reset process")
    public ResponseEntity<ResponseDTO<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.initiatePasswordReset(request.getEmail(), request.getPhone(), request.getChannel());
        return ResponseEntity.ok(ResponseDTO.success(null, "Password reset instructions sent"));
    }
    
    @PostMapping("/reset")
    @Operation(summary = "Reset password", description = "Reset password using token or OTP")
    public ResponseEntity<ResponseDTO<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.verifyAndResetPassword(request);
        return ResponseEntity.ok(ResponseDTO.success(null, "Password reset successfully"));
    }
    
    @PostMapping("/otp/send")
    @Operation(summary = "Send OTP", description = "Send OTP for phone registration or login")
    public ResponseEntity<ResponseDTO<Void>> sendOtp(@RequestParam String destination, @RequestParam String purpose) {
        OtpCode.OtpPurpose otpPurpose = OtpCode.OtpPurpose.valueOf(purpose.toUpperCase());
        otpService.generateAndSendOtp(destination, otpPurpose);
        return ResponseEntity.ok(ResponseDTO.success(null, "OTP sent successfully"));
    }
}
