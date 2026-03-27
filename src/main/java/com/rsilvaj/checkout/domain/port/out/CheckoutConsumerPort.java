package com.rsilvaj.checkout.domain.port.out;

import com.rsilvaj.checkout.domain.model.Checkout;

public interface CheckoutConsumerPort {

    public void consume(Checkout checkout);

}
