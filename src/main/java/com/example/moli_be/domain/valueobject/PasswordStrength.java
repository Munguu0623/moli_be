package com.example.moli_be.domain.valueobject;

import java.util.regex.Pattern;

import lombok.Getter;

@Getter
public class PasswordStrength {
    
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );
    
    private final String password;
    private final boolean isValid;
    private final String errorMessage;
    
    public PasswordStrength(String password) {
        this.password = password;
        this.isValid = validatePassword(password);
        this.errorMessage = isValid ? null : generateErrorMessage(password);
    }
    
    private boolean validatePassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }
    
    private String generateErrorMessage(String password) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters long";
        }
        
        StringBuilder errors = new StringBuilder("Password must contain: ");
        boolean hasErrors = false;
        
        if (!password.matches(".*[a-z].*")) {
            errors.append("lowercase letter, ");
            hasErrors = true;
        }
        if (!password.matches(".*[A-Z].*")) {
            errors.append("uppercase letter, ");
            hasErrors = true;
        }
        if (!password.matches(".*\\d.*")) {
            errors.append("number, ");
            hasErrors = true;
        }
        if (!password.matches(".*[@$!%*?&].*")) {
            errors.append("special character (@$!%*?&), ");
            hasErrors = true;
        }
        
        if (hasErrors) {
            return errors.toString().replaceAll(", $", "");
        }
        
        return "Invalid password format";
    }
    
    public static PasswordStrength of(String password) {
        return new PasswordStrength(password);
    }
}
