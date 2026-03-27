package com.rsilvaj.checkout.domain.exception;

public class CheckoutItemCannotBeRemovedException extends Exception {
    public CheckoutItemCannotBeRemovedException(String message) {
        super(message);
    }
}
