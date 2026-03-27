package com.rsilvaj.checkout.domain.model;

import com.rsilvaj.checkout.domain.exception.CheckoutCannotBeModifiedException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeEmptyException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeRemovedException;
import com.rsilvaj.checkout.domain.model.enums.CheckoutStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckoutTest {

    @Test
    void createCheckout_shouldStartCreatedAndEmpty() {
        Checkout checkout = new Checkout("silva");
        assertNotNull(checkout.getCheckoutCode());
        assertEquals("silva", checkout.getUsername());
        assertEquals(CheckoutStatus.CREATED, checkout.getStatus());
        assertTrue(checkout.getItems().isEmpty());
        assertNotNull(checkout.getCreatedAt());
    }

    @Test
    void addItem_shouldAddAndRecalculateTotal() throws CheckoutCannotBeModifiedException {
        Checkout checkout = new Checkout("silva");
        checkout.addItem(new CheckoutItem.Builder()
                .productCode("P1")
                .productName("Keyboard")
                .price(new BigDecimal("100.00"))
                .quantity(2)
                .build());
        assertEquals(1, checkout.getItems().size());
        assertEquals(new BigDecimal("200.00"), checkout.getTotalAmount());
        assertNotNull(checkout.getUpdatedAt());
    }

    @Test
    void removeItem_shouldRemoveAndRecalculateTotal() throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeRemovedException {
        Checkout checkout = new Checkout("silva");
        checkout.addItem(new CheckoutItem.Builder()
                .productCode("P1")
                .productName("Keyboard")
                .price(new BigDecimal("100.00"))
                .quantity(2)
                .build());
        checkout.addItem(new CheckoutItem.Builder()
                .productCode("P2")
                .productName("Mouse")
                .price(new BigDecimal("50.00"))
                .quantity(1)
                .build());
        checkout.removeItem("P1");
        assertEquals(1, checkout.getItems().size());
        assertEquals("P2", checkout.getItems().getFirst().getProductCode());
        assertEquals(new BigDecimal("50.00"), checkout.getTotalAmount());
    }

    @Test
    void removeItem_whenEmpty_shouldThrow() {
        Checkout checkout = new Checkout("silva");

        assertThrows(CheckoutItemCannotBeRemovedException.class, () -> checkout.removeItem("P1"));
    }

    @Test
    void confirm_whenNoItems_shouldThrow() {
        Checkout checkout = new Checkout("silva");
        assertThrows(CheckoutItemCannotBeEmptyException.class, checkout::confirm);
    }

    @Test
    void confirm_withItems_shouldCompleteCheckout() throws Exception {
        Checkout checkout = new Checkout("silva");
        checkout.addItem(new CheckoutItem.Builder()
                .productCode("P1")
                .productName("Keyboard")
                .price(new BigDecimal("100.00"))
                .quantity(1)
                .build());
        checkout.confirm();
        assertEquals(CheckoutStatus.COMPLETED, checkout.getStatus());
        assertNotNull(checkout.getUpdatedAt());
    }

    @Test
    void cancel_afterCompletion_shouldThrow() throws Exception {
        Checkout checkout = new Checkout("silva");
        checkout.addItem(new CheckoutItem.Builder()
                .productCode("P1")
                .productName("Keyboard")
                .price(new BigDecimal("100.00"))
                .quantity(1)
                .build());
        checkout.confirm();

        assertThrows(CheckoutCannotBeModifiedException.class, checkout::cancel);
    }

    @Test
    void addItem_afterCancellation_shouldThrow() throws Exception {
        Checkout checkout = new Checkout("silva");
        checkout.cancel();
        assertThrows(CheckoutCannotBeModifiedException.class, () -> checkout.addItem(
                new CheckoutItem.Builder()
                        .productCode("P1")
                        .productName("Keyboard")
                        .price(new BigDecimal("100.00"))
                        .quantity(1)
                        .build()
        ));
    }
}

