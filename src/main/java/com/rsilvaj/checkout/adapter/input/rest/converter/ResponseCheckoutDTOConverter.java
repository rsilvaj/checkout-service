package com.rsilvaj.checkout.adapter.input.rest.converter;

import com.rsilvaj.checkout.adapter.input.rest.dto.ResponseCheckoutDTO;
import com.rsilvaj.checkout.adapter.input.rest.dto.ResponseCheckoutItemDTO;
import com.rsilvaj.checkout.domain.model.Checkout;

public class ResponseCheckoutDTOConverter {

    private ResponseCheckoutDTOConverter() {
        // Private constructor to prevent instantiation
    }

    /**
     * Convert Model Checkout into ResponseCheckoutDTO.
     *
     * @param checkout The checkout domain model to convert
     */
    public static ResponseCheckoutDTO convertCheckoutToResponseCheckoutDTO(Checkout checkout) {
        return new ResponseCheckoutDTO(checkout.getUsername(),
                checkout.getTotalAmount(),
                checkout.getCreatedAt(),
                checkout.getUpdatedAt(),
                checkout.getItems()
                        .stream()
                        .map(checkoutItem -> new ResponseCheckoutItemDTO(checkoutItem.getProductName(),
                                checkoutItem.getPrice(), checkoutItem.getQuantity()))
                        .toList());
    }

}
