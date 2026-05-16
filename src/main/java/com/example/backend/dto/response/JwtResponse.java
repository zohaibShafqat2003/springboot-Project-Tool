package com.example.backend.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private List<String> roles;
    private String fullName;
    private String photoUrl;

    public JwtResponse(String accessToken, Long id, String username, String email, List<String> roles,
                       String fullName, String photoUrl) {
        this.token = accessToken;
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
        this.fullName = fullName;
        this.photoUrl = photoUrl;
    }
}