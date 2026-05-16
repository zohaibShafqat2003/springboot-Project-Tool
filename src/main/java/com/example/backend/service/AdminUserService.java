package com.example.backend.service;

import com.example.backend.model.User;

import java.util.List;
import java.util.Set;

public interface AdminUserService {
    List<User> listAllUsers();
    User getUserById(Long id);
    void updateUserRoles(Long id, Set<String> roles);
    void setUserEnabled(Long id, boolean enabled);
    void deleteUserById(Long id);
}

