package com.rsilvaj.checkout.domain.port.in;

import com.rsilvaj.checkout.domain.exception.CheckoutNotFoundException;
import com.rsilvaj.checkout.domain.model.Checkout;
import com.rsilvaj.checkout.domain.model.enums.CheckoutStatus;

public interface ShowCheckoutUseCase {

    public Checkout showCheckout(String checkoutCode) throws CheckoutNotFoundException;

    public CheckoutStatus showCheckoutStatus(String checkoutCode) throws CheckoutNotFoundException;

}
