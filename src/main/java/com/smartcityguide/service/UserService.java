package com.smartcityguide.service;

import com.smartcityguide.dto.RegisterRequest;
import com.smartcityguide.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User register(RegisterRequest request);
    Optional<User> findByUsername(String username);
    Optional<User> findById(Long id);
    User getCurrentUser(String username);
    List<User> findAll();
    long countUsers();
    void updateProfile(Long userId, String fullName, String phone);
    void deleteUser(Long id);
}
