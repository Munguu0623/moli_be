package com.example.moli_be.infrastructure.service;

import org.springframework.stereotype.Service;

import com.example.moli_be.domain.ports.EmailNotificationPort;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailNotificationService implements EmailNotificationPort {
    
    @Override
    public void sendPasswordResetEmail(String email, String resetToken) {
        // TODO: Implement actual email sending with SendGrid/SES
        log.info("Sending password reset email to: {} with token: {}", email, resetToken);
        // Placeholder implementation - in real scenario, send actual email
    }
    
    @Override
    public void sendOtpEmail(String email, String otpCode) {
        // TODO: Implement actual email sending with SendGrid/SES
        log.info("Sending OTP email to: {} with code: {}", email, otpCode);
        // Placeholder implementation - in real scenario, send actual email
    }
    
    @Override
    public void sendWelcomeEmail(String email, String fullName) {
        // TODO: Implement actual email sending with SendGrid/SES
        log.info("Sending welcome email to: {} for user: {}", email, fullName);
        // Placeholder implementation - in real scenario, send actual email
    }
}
