package com.rsilvaj.checkout.adapter.input.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ResponseCheckoutDTO(
        String username,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<ResponseCheckoutItemDTO> responseCheckoutItemDTOList) {
}
