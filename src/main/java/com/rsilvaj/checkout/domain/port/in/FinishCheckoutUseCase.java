package com.rsilvaj.checkout.domain.port.in;

import com.rsilvaj.checkout.domain.exception.CheckoutCannotBeModifiedException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeEmptyException;
import com.rsilvaj.checkout.domain.exception.CheckoutNotFoundException;

public interface FinishCheckoutUseCase {

    public void confirmCheckout(String checkoutCode) throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeEmptyException, CheckoutNotFoundException;

    public void cancelCheckout(String checkoutCode) throws CheckoutCannotBeModifiedException, CheckoutNotFoundException;

}
