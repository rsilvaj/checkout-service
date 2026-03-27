package com.rsilvaj.checkout.domain.exception;

public class CheckoutItemCannotBeEmptyException extends Exception {
    public CheckoutItemCannotBeEmptyException(String message) {
        super(message);
    }
}