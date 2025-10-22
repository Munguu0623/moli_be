package com.example.moli_be.domain.ports;

public interface EmailNotificationPort {
    
    void sendPasswordResetEmail(String email, String resetToken);
    
    void sendOtpEmail(String email, String otpCode);
    
    void sendWelcomeEmail(String email, String fullName);
}
