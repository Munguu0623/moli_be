package com.example.moli_be.infrastructure.service;

import org.springframework.stereotype.Service;

import com.example.moli_be.domain.ports.SmsNotificationPort;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SmsNotificationService implements SmsNotificationPort {
    
    @Override
    public void sendOtpSms(String phone, String otpCode) {
        // TODO: Implement actual SMS sending with Twilio/AWS SNS
        log.info("Sending OTP SMS to: {} with code: {}", phone, otpCode);
        // Placeholder implementation - in real scenario, send actual SMS
    }
    
    @Override
    public void sendPasswordResetSms(String phone, String resetToken) {
        // TODO: Implement actual SMS sending with Twilio/AWS SNS
        log.info("Sending password reset SMS to: {} with token: {}", phone, resetToken);
        // Placeholder implementation - in real scenario, send actual SMS
    }
}
