package com.example.moli_be.config;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.moli_be.domain.entity.User;
import com.example.moli_be.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class DatabaseInitializationService implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.email:admin@moli.mn}")
    private String adminEmail;

    @Value("${app.bootstrap.admin.password:Admin#1234}")
    private String adminPassword;

    @Value("${app.bootstrap.expert.email:expert@moli.mn}")
    private String expertEmail;

    @Value("${app.bootstrap.expert.password:Expert#1234}")
    private String expertPassword;

    @Value("${app.bootstrap.student.email:student@moli.mn}")
    private String studentEmail;

    @Value("${app.bootstrap.student.password:Student#1234}")
    private String studentPassword;

    @Override
    public void run(ApplicationArguments args) {
        seedAdmin();
        seedExpert();
        seedStudent();
    }

    private void seedAdmin() {
        log.info("Checking if admin user exists: {}", adminEmail);
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Super admin already exists: {}", adminEmail);
            return;
        }
        log.info("Creating new admin user: {}", adminEmail);
        User admin = User.builder()
                .fullName("Super Admin")
                .email(adminEmail)
                .passwordDigest(passwordEncoder.encode(adminPassword))
                .role(User.Role.ADMIN)
                .locale("mn")
                .tosVersion("1.0")
                .tosAcceptedAt(LocalDateTime.now())
                .isActive(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
        User savedAdmin = userRepository.save(admin);
        log.info("Super admin user created with ID: {} and email: {}", savedAdmin.getId(), savedAdmin.getEmail());
    }

    private void seedExpert() {
        if (userRepository.existsByEmail(expertEmail)) {
            log.info("Expert user already exists: {}", expertEmail);
            return;
        }
        User expert = User.builder()
                .fullName("Default Expert")
                .email(expertEmail)
                .passwordDigest(passwordEncoder.encode(expertPassword))
                .role(User.Role.EXPERT)
                .locale("mn")
                .tosVersion("1.0")
                .tosAcceptedAt(LocalDateTime.now())
                .isActive(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
        userRepository.save(expert);
        log.info("Expert user created: {}", expertEmail);
    }

    private void seedStudent() {
        if (userRepository.existsByEmail(studentEmail)) {
            log.info("Student user already exists: {}", studentEmail);
            return;
        }
        User student = User.builder()
                .fullName("Default Student")
                .email(studentEmail)
                .passwordDigest(passwordEncoder.encode(studentPassword))
                .role(User.Role.STUDENT)
                .locale("mn")
                .tosVersion("1.0")
                .tosAcceptedAt(LocalDateTime.now())
                .isActive(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
        userRepository.save(student);
        log.info("Student user created: {}", studentEmail);
    }
}