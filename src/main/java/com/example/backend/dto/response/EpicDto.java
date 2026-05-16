package com.example.backend.dto.response;

import java.time.LocalDateTime;

public record EpicDto(
        Long id,
        String name,
        String description,
        Long projectId,
        Long createdById,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
