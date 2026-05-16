package com.example.backend.dto.request;

import com.example.backend.validation.DateRange;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@DateRange(start = "startDate", end = "endDate")
public record UpdateProjectRequest(
        @NotBlank String name,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @Min(1) Integer durationDays,
        @NotNull @DecimalMin("0.0") BigDecimal approxValue,
        @Size(max = 2000) String narrativeDescription,
        @Size(max = 2000) String actualServicesDescription,
        @NotNull @Positive Long clientId,
        @NotNull @Positive Long countryId,
        @NotNull @Positive Long cityId,
        String consultantName,
        @NotEmpty Set<@NotNull @Positive Long> teamMemberIds
) {}