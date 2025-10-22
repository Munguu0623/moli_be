package com.example.moli_be.api.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordRequest {
    
    private String email;
    
    private String phone;
    
    private String channel; // "email" or "sms"
    
    public boolean isEmailChannel() {
        return email != null && !email.trim().isEmpty();
    }
    
    public boolean isPhoneChannel() {
        return phone != null && !phone.trim().isEmpty();
    }
}
