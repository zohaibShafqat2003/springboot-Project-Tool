package com.example.backend.dto.response;

public record CityDto(
        Long id,
        String name,
        Long countryId,
        String countryName
) {}