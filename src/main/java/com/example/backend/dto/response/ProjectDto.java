package com.example.backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ProjectDto(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        Integer durationDays,
        BigDecimal approxValue,
        String narrativeDescription,
        String actualServicesDescription,
        Long clientId,
        String clientName,
        Long countryId,
        String countryName,
        Long cityId,
        String cityName,
        String consultantName,
        List<Long> teamMemberIds,
        Long createdById,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}