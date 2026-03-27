package com.rsilvaj.checkout.domain.port.in;

import com.rsilvaj.checkout.domain.exception.CheckoutCannotBeModifiedException;
import com.rsilvaj.checkout.domain.exception.CheckoutItemCannotBeRemovedException;
import com.rsilvaj.checkout.domain.exception.CheckoutNotFoundException;

public interface RemoveItemUseCase {

    public void removeItem(String checkoutCode,
                           String productCode) throws CheckoutCannotBeModifiedException, CheckoutItemCannotBeRemovedException, CheckoutNotFoundException;

}
