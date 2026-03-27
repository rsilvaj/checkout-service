package com.rsilvaj.checkout.adapter.input.rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record RequestCheckoutItemDTO(
        @NotNull String productCode,
        @NotNull String productName,
        @PositiveOrZero BigDecimal price,
        @Positive Integer quantity) {
}
