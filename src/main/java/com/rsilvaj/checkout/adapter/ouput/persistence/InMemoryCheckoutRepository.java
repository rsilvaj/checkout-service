package com.rsilvaj.checkout.adapter.ouput.persistence;

import com.rsilvaj.checkout.domain.model.Checkout;
import com.rsilvaj.checkout.domain.port.out.CheckoutRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

// Simple in-memory implementation.
@Component
public class InMemoryCheckoutRepository implements CheckoutRepositoryPort {

    private final Map<String, Checkout> map = new HashMap<>();

    @Override
    public void save(Checkout checkout) {
        map.put(checkout.getCheckoutCode(), checkout);
    }

    @Override
    public void remove(String checkoutCode) {
        map.remove(checkoutCode);
    }

    @Override
    public Checkout findByCheckoutCode(String checkoutCode) {
        return map.get(checkoutCode);
    }
}
