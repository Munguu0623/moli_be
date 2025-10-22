package com.example.moli_be.user.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.moli_be.domain.entity.User;
import com.example.moli_be.user.entity.CustomUserDetails;
import com.example.moli_be.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Loading user by username: {}", username);
        
        // Try to find by email first, then by phone
        Optional<User> userByEmail = userRepository.findByEmail(username);
        log.info("User found by email: {}", userByEmail.isPresent());
        
        if (userByEmail.isPresent()) {
            log.info("User found by email: {} with role: {}", username, userByEmail.get().getRole());
            return new CustomUserDetails(userByEmail.get());
        }
        
        Optional<User> userByPhone = userRepository.findByPhone(username);
        log.info("User found by phone: {}", userByPhone.isPresent());
        
        if (userByPhone.isPresent()) {
            log.info("User found by phone: {} with role: {}", username, userByPhone.get().getRole());
            return new CustomUserDetails(userByPhone.get());
        }
        
        log.warn("User not found with username: {}", username);
        throw new UsernameNotFoundException("User not found with username: " + username);
    }
}
