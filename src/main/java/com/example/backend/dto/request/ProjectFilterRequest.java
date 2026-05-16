package com.example.backend.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProjectFilterRequest(
        int page,
        int size,
        String[] sort,
        String searchTerm,
        String name,
        Integer durationDays,
        LocalDate startDateAfter,
        LocalDate startDateBefore,
        LocalDate endDateAfter,
        LocalDate endDateBefore,
        BigDecimal minBudget,
        BigDecimal maxBudget,
        Long countryId,
        Long cityId,
        Long clientId,
        String clientName,
        List<Long> teamMemberIds
) {
    public ProjectFilterRequest {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;
        if (sort == null) sort = new String[]{"id,asc"};
    }
}