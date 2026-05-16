package com.example.backend.dto.response;

import java.time.LocalDateTime;

public record StoryDto(
        Long id,
        String name,
        String description,
        String status,
        String priority,
        Long epicId,
        Long assigneeId,
        Long createdById,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

