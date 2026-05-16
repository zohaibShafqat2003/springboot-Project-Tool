package com.example.backend.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SprintResponse(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        Long projectId,
        Long createdById,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}