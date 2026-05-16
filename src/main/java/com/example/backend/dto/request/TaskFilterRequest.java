package com.example.backend.dto.request;

import jakarta.validation.constraints.*;

public record TaskFilterRequest(
        Long projectId,
        Long epicId,
        Long storyId,
        Long sprintId,
        Long assigneeId,
        @Pattern(regexp = "TODO|IN_PROGRESS|DONE", message = "Invalid status")
        String status,
        @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "Invalid priority")
        String priority,
        String searchTerm,
        @Min(0) int page,
        @Min(1) @Max(100) int size,
        String sort
) {
    public TaskFilterRequest withDefaults() {
        return new TaskFilterRequest(
                projectId,
                epicId,
                storyId,
                sprintId,
                assigneeId,
                status,
                priority,
                searchTerm,
                page < 0 ? 0 : page,
                size < 1 ? 10 : Math.min(size, 100),
                sort == null || sort.isBlank() ? "id,asc" : sort
        );
    }
}