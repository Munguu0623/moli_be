package com.example.moli_be.domain.valueobject;

import java.util.regex.Pattern;

import lombok.Getter;

@Getter
public class Phone {
    
    // E.164 format: +[country code][number] (max 15 digits)
    private static final Pattern E164_PATTERN = Pattern.compile("^\\+[1-9]\\d{1,14}$");
    
    private final String value;
    private final boolean isValid;
    private final String errorMessage;
    
    public Phone(String phone) {
        this.value = phone;
        this.isValid = validatePhone(phone);
        this.errorMessage = isValid ? null : "Phone number must be in E.164 format (+country code + number, max 15 digits)";
    }
    
    private boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return E164_PATTERN.matcher(phone.trim()).matches();
    }
    
    public static Phone of(String phone) {
        return new Phone(phone);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
