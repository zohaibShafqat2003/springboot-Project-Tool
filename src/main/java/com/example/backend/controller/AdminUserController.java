// src/main/java/com/example/backend/controller/AdminUserController.java
package com.example.backend.controller;

import com.example.backend.dto.response.MessageResponse;
import com.example.backend.dto.response.UserProfileDto;
import com.example.backend.model.User;
import com.example.backend.service.AdminUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "http://localhost:5174", maxAge = 3600)
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<UserProfileDto> listAll() {
        return adminUserService.listAllUsers()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public UserProfileDto getOne(@PathVariable Long id) {
        return toDto(adminUserService.getUserById(id));
    }

    @PutMapping("/{id}/roles")
    public MessageResponse updateRoles(
            @PathVariable Long id,
            @RequestBody Set<String> roles
    ) {
        adminUserService.updateUserRoles(id, roles);
        return new MessageResponse("Roles updated");
    }

    @PutMapping("/{id}/status")
    public MessageResponse toggleEnabled(
            @PathVariable Long id,
            @RequestParam boolean enabled
    ) {
        adminUserService.setUserEnabled(id, enabled);
        return new MessageResponse("User " + (enabled ? "enabled" : "disabled"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteUser(@PathVariable Long id) {
        adminUserService.deleteUserById(id);
        return ResponseEntity.ok(new MessageResponse("User deleted successfully"));
    }

    private UserProfileDto toDto(User u) {
        var roles = u.getRoles()
                .stream()
                .map(r -> r.getName().name())
                .toList();

        return new UserProfileDto(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getPhotoUrl(),
                roles
        );
    }
}
