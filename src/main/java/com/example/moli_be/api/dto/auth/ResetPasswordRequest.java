package com.example.moli_be.api.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {
    
    // For email reset
    private String resetToken;
    
    // For phone reset
    private String phone;
    private String otpCode;
    
    @NotBlank(message = "New password is required")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must be at least 8 characters with uppercase, lowercase, number and special character")
    private String newPassword;
    
    public boolean isEmailReset() {
        return resetToken != null && !resetToken.trim().isEmpty();
    }
    
    public boolean isPhoneReset() {
        return phone != null && !phone.trim().isEmpty() && 
               otpCode != null && !otpCode.trim().isEmpty();
    }
}
