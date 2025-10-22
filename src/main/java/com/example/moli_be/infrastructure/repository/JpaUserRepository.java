package com.example.moli_be.infrastructure.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.moli_be.domain.entity.User;
import com.example.moli_be.user.repository.UserRepository;

@Repository
public interface JpaUserRepository extends JpaRepository<User, UUID>, UserRepository {
    
    @Override
    Optional<User> findByEmail(String email);
    
    @Override
    Optional<User> findByPhone(String phone);
    
    @Override
    boolean existsByEmail(String email);
    
    @Override
    boolean existsByPhone(String phone);
}
