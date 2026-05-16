// src/main/java/com/example/backend/validation/DateRange.java
package com.example.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateRangeValidator.class)
@Documented
public @interface DateRange {
    String message() default "startDate must be on or before endDate";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    /** name of the “start” property */
    String start();

    /** name of the “end” property */
    String end();
}
