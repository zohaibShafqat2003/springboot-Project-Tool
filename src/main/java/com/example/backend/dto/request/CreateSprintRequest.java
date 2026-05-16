package com.example.backend.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;


public record CreateSprintRequest(
        @NotBlank @Size(max = 255) String name,
        LocalDate startDate,
        LocalDate endDate,
        @NotNull @Positive Long projectId
) {}
