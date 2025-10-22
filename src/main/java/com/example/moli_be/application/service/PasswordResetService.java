package com.example.moli_be.application.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.moli_be.api.dto.auth.ResetPasswordRequest;
import com.example.moli_be.application.exception.ExpiredTokenException;
import com.example.moli_be.application.exception.InvalidCredentialsException;
import com.example.moli_be.domain.entity.OtpCode;
import com.example.moli_be.domain.entity.PasswordReset;
import com.example.moli_be.domain.entity.User;
import com.example.moli_be.domain.ports.EmailNotificationPort;
import com.example.moli_be.domain.ports.PasswordResetRepository;
import com.example.moli_be.domain.ports.SmsNotificationPort;
import com.example.moli_be.domain.valueobject.PasswordStrength;
import com.example.moli_be.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {
    
    private final UserRepository userRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final EmailNotificationPort emailNotificationPort;
    private final SmsNotificationPort smsNotificationPort;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${app.password-reset.expiration-minutes:60}")
    private int resetExpirationMinutes;
    
    @Transactional
    public void initiatePasswordReset(String email, String phone, String channel) {
        User user = null;
        String destination = null;
        
        if (email != null && !email.trim().isEmpty()) {
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isEmpty()) {
                log.warn("Password reset requested for non-existent email: {}", email);
                return; // Don't reveal if user exists or not
            }
            user = userOpt.get();
            destination = email;
        } else if (phone != null && !phone.trim().isEmpty()) {
            Optional<User> userOpt = userRepository.findByPhone(phone);
            if (userOpt.isEmpty()) {
                log.warn("Password reset requested for non-existent phone: {}", phone);
                return; // Don't reveal if user exists or not
            }
            user = userOpt.get();
            destination = phone;
        } else {
            throw new IllegalArgumentException("Either email or phone must be provided");
        }
        
        // Clean up existing reset tokens for this user
        passwordResetRepository.deleteByUserId(user.getId());
        
        // Generate reset token
        String resetToken = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(resetExpirationMinutes);
        
        PasswordReset passwordReset = PasswordReset.builder()
                .userId(user.getId())
                .resetToken(resetToken)
                .expiresAt(expiresAt)
                .build();
        
        passwordResetRepository.save(passwordReset);
        
        // Send reset notification
        if ("email".equals(channel) || email != null) {
            emailNotificationPort.sendPasswordResetEmail(destination, resetToken);
            log.info("Password reset email sent to: {}", destination);
        } else if ("sms".equals(channel) || phone != null) {
            smsNotificationPort.sendPasswordResetSms(destination, resetToken);
            log.info("Password reset SMS sent to: {}", destination);
        }
    }
    
    @Transactional
    public void verifyAndResetPassword(ResetPasswordRequest request) {
        if (request.isEmailReset()) {
            resetPasswordWithToken(request.getResetToken(), request.getNewPassword());
        } else if (request.isPhoneReset()) {
            resetPasswordWithOtp(request.getPhone(), request.getOtpCode(), request.getNewPassword());
        } else {
            throw new IllegalArgumentException("Either reset token or phone+OTP must be provided");
        }
    }
    
    private void resetPasswordWithToken(String resetToken, String newPassword) {
        Optional<PasswordReset> resetOpt = passwordResetRepository.findByResetToken(resetToken);
        
        if (resetOpt.isEmpty()) {
            throw new InvalidCredentialsException("Invalid reset token");
        }
        
        PasswordReset passwordReset = resetOpt.get();
        
        if (passwordReset.isExpired()) {
            throw new ExpiredTokenException("Reset token has expired");
        }
        
        if (passwordReset.isUsed()) {
            throw new InvalidCredentialsException("Reset token has already been used");
        }
        
        // Validate new password strength
        PasswordStrength passwordStrength = PasswordStrength.of(newPassword);
        if (!passwordStrength.isValid()) {
            throw new IllegalArgumentException(passwordStrength.getErrorMessage());
        }
        
        // Update user password
        Optional<User> userOpt = userRepository.findById(passwordReset.getUserId());
        if (userOpt.isEmpty()) {
            throw new InvalidCredentialsException("User not found");
        }
        
        User user = userOpt.get();
        user.setPasswordDigest(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // Mark reset token as used
        passwordReset.markAsUsed();
        passwordResetRepository.save(passwordReset);
        
        log.info("Password reset completed for user: {}", user.getId());
    }
    
    private void resetPasswordWithOtp(String phone, String otpCode, String newPassword) {
        // Verify OTP
        otpService.verifyOtp(phone, otpCode, OtpCode.OtpPurpose.RESET);
        
        // Find user
        Optional<User> userOpt = userRepository.findByPhone(phone);
        if (userOpt.isEmpty()) {
            throw new InvalidCredentialsException("User not found");
        }
        
        User user = userOpt.get();
        
        // Validate new password strength
        PasswordStrength passwordStrength = PasswordStrength.of(newPassword);
        if (!passwordStrength.isValid()) {
            throw new IllegalArgumentException(passwordStrength.getErrorMessage());
        }
        
        // Update password
        user.setPasswordDigest(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("Password reset completed for user: {} via OTP", user.getId());
    }
}
