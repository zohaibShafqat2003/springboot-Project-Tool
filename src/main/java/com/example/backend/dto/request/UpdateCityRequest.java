package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateCityRequest(
        @NotBlank String name,
        @NotNull @Positive Long countryId
) {}