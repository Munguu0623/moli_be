package com.example.moli_be.user.entity;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.moli_be.domain.entity.User;

import lombok.Data;

@Data
public class CustomUserDetails implements UserDetails {
    
    private final User user;
    
    public CustomUserDetails(User user) {
        this.user = user;
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }
    
    @Override
    public String getPassword() {
        return user.getPasswordDigest();
    }
    
    @Override
    public String getUsername() {
        return user.getEmail() != null ? user.getEmail() : user.getPhone();
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return user.getIsAccountNonLocked();
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return user.getIsCredentialsNonExpired();
    }
    
    @Override
    public boolean isEnabled() {
        return user.getIsEnabled();
    }
    
    public User user() {
        return user;
    }
}
