package com.example.backend.service;

import com.example.backend.model.User;

public interface VerificationTokenService {
    String createToken(User user);
    boolean verifyToken(String token);
}