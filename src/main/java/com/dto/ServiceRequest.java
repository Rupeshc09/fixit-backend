package com.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;
import jakarta.validation.constraints.Positive;

public record ServiceRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotNull @Positive Integer durationMins,
        @NotNull Long categoryId) {}