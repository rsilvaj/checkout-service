package com.rsilvaj.checkout.domain.port.out;

import com.rsilvaj.checkout.domain.model.Checkout;

public interface CheckoutRepositoryPort {

    public void save(Checkout checkout);

    public void remove(String checkoutCode);

    public Checkout findByCheckoutCode(String checkoutCode);

}
