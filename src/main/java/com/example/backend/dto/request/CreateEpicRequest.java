package com.example.backend.dto.request;
import jakarta.validation.constraints.*;
public record CreateEpicRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 2000) String description,
        @NotNull @Positive Long projectId
) {}
