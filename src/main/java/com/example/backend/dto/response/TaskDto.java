package com.example.backend.dto.response;

import java.time.LocalDateTime;

public record TaskDto(
        Long id,
        String name,
        String description,
        String status,
        String priority,
        Long storyId,
        Long assigneeId,
        Long createdById,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
