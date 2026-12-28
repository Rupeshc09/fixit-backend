package com.dto;

import java.math.BigDecimal;

public record ServiceResponse(
        Long serviceId, String name, BigDecimal price,
        Integer durationMins, Long categoryId, String categoryName) {}