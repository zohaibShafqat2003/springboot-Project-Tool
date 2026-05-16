package com.example.backend.validation;

import com.example.backend.dto.request.CreateProjectRequest;
import com.example.backend.dto.request.UpdateProjectRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class DateRangeValidator implements ConstraintValidator<DateRange, Object> {
    private String startField;
    private String endField;

    @Override
    public void initialize(DateRange ann) {
        this.startField = ann.start();
        this.endField = ann.end();
    }

    @Override
    public boolean isValid(Object dto, ConstraintValidatorContext ctx) {
        if (!(dto instanceof CreateProjectRequest || dto instanceof UpdateProjectRequest)) {
            return true;
        }
        LocalDate start, end;
        if (dto instanceof CreateProjectRequest req) {
            start = req.startDate();
            end = req.endDate();
        } else {
            UpdateProjectRequest req = (UpdateProjectRequest) dto;
            start = req.startDate();
            end = req.endDate();
        }
        if (start == null || end == null) {
            return true;
        }
        if (start.isAfter(end)) {
            ctx.disableDefaultConstraintViolation();
            ctx.buildConstraintViolationWithTemplate(
                    String.format("%s must be on or before %s", startField, endField)
            ).addConstraintViolation();
            return false;
        }
        return true;
    }
}