package com.rsilvaj.checkout.domain.service;

import com.rsilvaj.checkout.domain.exception.CheckoutNotFoundException;
import com.rsilvaj.checkout.domain.model.Checkout;
import com.rsilvaj.checkout.domain.model.enums.CheckoutStatus;
import com.rsilvaj.checkout.domain.port.out.CheckoutConsumerPort;
import com.rsilvaj.checkout.domain.port.out.CheckoutRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private CheckoutRepositoryPort checkoutRepositoryPort;

    @Mock
    private CheckoutConsumerPort checkoutConsumerPort;

    @InjectMocks
    private CheckoutService checkoutService;

    @Captor
    private ArgumentCaptor<Checkout> checkoutCaptor;

    private Checkout checkout;

    @BeforeEach
    void setUp() {
        checkout = new Checkout("silva");
    }

    @Test
    void createCheckout_shouldPersistAndReturnCode() {
        String checkoutCode = checkoutService.createCheckout("silva");
        assertNotNull(checkoutCode);
        verify(checkoutRepositoryPort, times(1)).save(any(Checkout.class));
    }

    @Test
    void addItem_whenCheckoutExists_shouldSaveUpdatedCheckout() throws Exception {
        when(checkoutRepositoryPort.findByCheckoutCode("checkout-code")).thenReturn(checkout);
        checkoutService.addItem("checkout-code", "P1", "Keyboard", new BigDecimal("100.00"), 2);
        verify(checkoutRepositoryPort).findByCheckoutCode("checkout-code");
        verify(checkoutRepositoryPort).save(checkoutCaptor.capture());
        Checkout savedCheckout = checkoutCaptor.getValue();
        assertEquals(1, savedCheckout.getItems().size());
        assertEquals("P1", savedCheckout.getItems().getFirst().getProductCode());
        assertEquals(new BigDecimal("200.00"), savedCheckout.getTotalAmount());
    }

    @Test
    void addItem_whenCheckoutNotFound_shouldThrow() {
        when(checkoutRepositoryPort.findByCheckoutCode("MISSING")).thenReturn(null);
        assertThrows(CheckoutNotFoundException.class,
                () -> checkoutService.addItem("MISSING", "P1", "Keyboard", new BigDecimal("100.00"), 1));
        verify(checkoutRepositoryPort, never()).save(any());
    }

    @Test
    void removeItem_whenCheckoutExists_shouldSaveUpdatedCheckout() throws Exception {
        checkout.addItem(new com.rsilvaj.checkout.domain.model.CheckoutItem.Builder()
                .productCode("P1")
                .productName("Keyboard")
                .price(new BigDecimal("100.00"))
                .quantity(1)
                .build());
        when(checkoutRepositoryPort.findByCheckoutCode("checkout-code")).thenReturn(checkout);
        checkoutService.removeItem("checkout-code", "P1");
        verify(checkoutRepositoryPort).save(checkoutCaptor.capture());
        assertTrue(checkoutCaptor.getValue().getItems().isEmpty());
    }

    @Test
    void showCheckout_whenFound_shouldReturnCheckout() throws Exception {
        when(checkoutRepositoryPort.findByCheckoutCode("checkout-code")).thenReturn(checkout);
        Checkout result = checkoutService.showCheckout("checkout-code");
        assertSame(checkout, result);
    }

    @Test
    void showCheckout_whenMissing_shouldThrow() {
        when(checkoutRepositoryPort.findByCheckoutCode("MISSING")).thenReturn(null);
        assertThrows(CheckoutNotFoundException.class, () -> checkoutService.showCheckout("MISSING"));
    }

    @Test
    void showCheckoutStatus_whenFound_shouldReturnStatus() throws Exception {
        when(checkoutRepositoryPort.findByCheckoutCode("checkout-code")).thenReturn(checkout);
        CheckoutStatus status = checkoutService.showCheckoutStatus("checkout-code");
        assertEquals(CheckoutStatus.CREATED, status);
    }

    @Test
    void confirmCheckout_shouldSaveAndPublishEvent() throws Exception {
        checkout.addItem(new com.rsilvaj.checkout.domain.model.CheckoutItem.Builder()
                .productCode("P1")
                .productName("Keyboard")
                .price(new BigDecimal("100.00"))
                .quantity(1)
                .build());
        when(checkoutRepositoryPort.findByCheckoutCode("checkout-code")).thenReturn(checkout);
        checkoutService.confirmCheckout("checkout-code");
        verify(checkoutRepositoryPort).save(checkout);
        verify(checkoutConsumerPort).consume(checkout);
        assertEquals(CheckoutStatus.COMPLETED, checkout.getStatus());
    }

    @Test
    void cancelCheckout_shouldSaveCancelledStatus() throws Exception {
        when(checkoutRepositoryPort.findByCheckoutCode("checkout-code")).thenReturn(checkout);
        checkoutService.cancelCheckout("checkout-code");
        verify(checkoutRepositoryPort).save(checkout);
        assertEquals(CheckoutStatus.CANCELLED, checkout.getStatus());
    }
}

