package com.example.moli_be.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.moli_be.application.exception.InvalidOtpException;
import com.example.moli_be.domain.entity.OtpCode;
import com.example.moli_be.domain.ports.EmailNotificationPort;
import com.example.moli_be.domain.ports.OtpCodeRepository;
import com.example.moli_be.domain.ports.SmsNotificationPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {
    
    private final OtpCodeRepository otpCodeRepository;
    private final EmailNotificationPort emailNotificationPort;
    private final SmsNotificationPort smsNotificationPort;
    
    @Value("${app.otp.expiration-minutes:10}")
    private int otpExpirationMinutes;
    
    @Value("${app.otp.max-attempts:3}")
    private int maxAttempts;
    
    private final Random random = new Random();
    
    @Transactional
    public void generateAndSendOtp(String destination, OtpCode.OtpPurpose purpose) {
        // Clean up any existing OTPs for this destination and purpose
        List<OtpCode> existingOtps = otpCodeRepository.findByDestination(destination);
        existingOtps.stream()
                .filter(otp -> otp.getPurpose() == purpose)
                .forEach(otp -> otpCodeRepository.deleteById(otp.getId()));
        
        // Generate new OTP
        String otpCode = generateOtpCode();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(otpExpirationMinutes);
        
        OtpCode otp = OtpCode.builder()
                .destination(destination)
                .code(otpCode)
                .purpose(purpose)
                .expiresAt(expiresAt)
                .attempts(0)
                .build();
        
        otpCodeRepository.save(otp);
        
        // Send OTP via appropriate channel
        if (isEmail(destination)) {
            emailNotificationPort.sendOtpEmail(destination, otpCode);
            log.info("OTP sent to email: {}", destination);
        } else if (isPhone(destination)) {
            smsNotificationPort.sendOtpSms(destination, otpCode);
            log.info("OTP sent to phone: {}", destination);
        }
    }
    
    @Transactional
    public boolean verifyOtp(String destination, String code, OtpCode.OtpPurpose purpose) {
        Optional<OtpCode> otpOpt = otpCodeRepository.findByDestinationAndCodeAndPurpose(destination, code, purpose);
        
        if (otpOpt.isEmpty()) {
            log.warn("OTP not found for destination: {} and purpose: {}", destination, purpose);
            throw new InvalidOtpException("Invalid OTP code");
        }
        
        OtpCode otp = otpOpt.get();
        
        // Check if OTP is expired
        if (otp.isExpired()) {
            log.warn("OTP expired for destination: {}", destination);
            throw new InvalidOtpException("OTP code has expired");
        }
        
        // Check if OTP is already consumed
        if (otp.isConsumed()) {
            log.warn("OTP already consumed for destination: {}", destination);
            throw new InvalidOtpException("OTP code has already been used");
        }
        
        // Check if max attempts exceeded
        if (otp.hasExceededMaxAttempts(maxAttempts)) {
            log.warn("Max attempts exceeded for destination: {}", destination);
            throw new InvalidOtpException("Maximum attempts exceeded");
        }
        
        // Verify the code
        if (!otp.getCode().equals(code)) {
            otp.incrementAttempts();
            otpCodeRepository.save(otp);
            log.warn("Invalid OTP code for destination: {}", destination);
            throw new InvalidOtpException("Invalid OTP code");
        }
        
        // Mark OTP as consumed
        otp.markAsConsumed();
        otpCodeRepository.save(otp);
        
        log.info("OTP verified successfully for destination: {}", destination);
        return true;
    }
    
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    @Transactional
    public void cleanupExpiredOtps() {
        log.info("Cleaning up expired OTPs");
        otpCodeRepository.deleteExpiredOtps();
    }
    
    private String generateOtpCode() {
        return String.format("%06d", random.nextInt(1000000));
    }
    
    private boolean isEmail(String destination) {
        return destination != null && destination.contains("@");
    }
    
    private boolean isPhone(String destination) {
        return destination != null && destination.startsWith("+");
    }
}
