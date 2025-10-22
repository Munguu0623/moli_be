package com.example.moli_be.domain.ports;

public interface SmsNotificationPort {
    
    void sendOtpSms(String phone, String otpCode);
    
    void sendPasswordResetSms(String phone, String resetToken);
}
