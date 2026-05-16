package com.example.backend.service.impl;

import com.example.backend.model.ERole;
import com.example.backend.model.Role;
import com.example.backend.model.User;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AdminUserService;

import org.slf4j.Logger;                      // ← add this
import org.slf4j.LoggerFactory;               // ← and this

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminUserServiceImpl implements AdminUserService {
    private static final Logger log =        // ← declare your logger
            LoggerFactory.getLogger(AdminUserServiceImpl.class);

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;

    public AdminUserServiceImpl(UserRepository userRepo, RoleRepository roleRepo) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> listAllUsers() {
        return userRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
    }

    @Override
    @Transactional
    public void updateUserRoles(Long id, Set<String> stringRoles) {
        log.debug("Updating roles for user {} → {}", id, stringRoles);

        User user = getUserById(id);

        Set<Role> roles = stringRoles.stream()
                .map(r -> {
                    String full = r.startsWith("ROLE_") ? r : "ROLE_" + r;
                    ERole e = ERole.valueOf(full);
                    return roleRepo.findByName(e)
                            .orElseThrow(() -> new IllegalArgumentException("Role not found: " + full));
                })
                .collect(Collectors.toSet());

        user.setRoles(roles);
        userRepo.save(user);
    }

    @Override
    @Transactional
    public void setUserEnabled(Long id, boolean enabled) {
        User user = getUserById(id);
        user.setEnabled(enabled);
        userRepo.save(user);
    }

    @Override
    @Transactional
    public void deleteUserById(Long id) {
        if (!userRepo.existsById(id)) {
            throw new IllegalArgumentException("User not found with id: " + id);
        }
        userRepo.deleteById(id);
    }
}
