package com.rsilvaj.checkout.adapter.input.rest.dto;

import java.math.BigDecimal;

public record ResponseCheckoutItemDTO(String productName,
                                      BigDecimal price,
                                      Integer quantity) {
}
