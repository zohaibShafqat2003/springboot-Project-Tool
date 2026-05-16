package com.example.backend.controller;

import com.example.backend.dto.response.UserDto;
import com.example.backend.repository.UserRepository;
import io.github.bucket4j.Bucket;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5174", maxAge = 3600)
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository userRepo;
    private final Bucket bucket;

    public UserController(UserRepository userRepo, Bucket rateLimitBucket) {
        this.userRepo = userRepo;
        this.bucket = rateLimitBucket;
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> listUsers() {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        List<UserDto> users = userRepo.findAll().stream()
                .map(u -> new UserDto(u.getId(), u.getUsername()))
                .toList();
        return ResponseEntity.ok(users);
    }
}