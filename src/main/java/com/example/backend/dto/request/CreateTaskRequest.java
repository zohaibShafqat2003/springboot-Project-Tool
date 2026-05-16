package com.example.backend.dto.request;

import jakarta.validation.constraints.*;

public record CreateTaskRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 2000) String description,
        String status,
        String priority,
        @NotNull @Positive Long storyId,
        Long assigneeId
) {}
