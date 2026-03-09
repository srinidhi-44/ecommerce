package com.example.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ecommerce.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // This is the missing piece! 
    // Spring Data JPA will automatically write the SQL for this.
    Optional<User> findByUsername(String username);
}