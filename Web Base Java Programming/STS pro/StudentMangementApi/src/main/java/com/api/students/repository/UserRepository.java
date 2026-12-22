package com.api.students.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.students.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
}