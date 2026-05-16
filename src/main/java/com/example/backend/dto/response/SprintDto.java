package com.example.backend.dto.response;

import java.time.*;
import java.util.*;
public record SprintDto(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        Long projectId,
        Set<Long> storyIds,
        Set<Long> taskIds,
        Long createdById,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
