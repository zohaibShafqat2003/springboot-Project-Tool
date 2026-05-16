package com.example.backend.dto.request;



import jakarta.validation.constraints.*;



public record UpdateEpicRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 2000) String description
) {}
