package com.rsilvaj.checkout.domain.port.in;

import com.rsilvaj.checkout.domain.exception.CheckoutCannotBeModifiedException;
import com.rsilvaj.checkout.domain.exception.CheckoutNotFoundException;

import java.math.BigDecimal;

public interface AddItemUseCase {

    public void addItem(String checkoutCode,
                        String productCode,
                        String productName,
                        BigDecimal price,
                        int quantity) throws CheckoutCannotBeModifiedException, CheckoutNotFoundException;

}
