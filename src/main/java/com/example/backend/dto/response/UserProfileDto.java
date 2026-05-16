// src/main/java/com/example/backend/dto/response/UserProfileDto.java
package com.example.backend.dto.response;

import java.util.List;

public record UserProfileDto(
        Long    id,
        String  username,
        String  email,
        String  fullName,
        String  photoUrl,
        List<String> roles
) {}
