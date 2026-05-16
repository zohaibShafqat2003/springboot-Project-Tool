package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateCountryRequest(
        @NotBlank String name
) {}
