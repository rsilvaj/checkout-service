package com.rsilvaj.checkout.adapter.ouput.consumer;

import com.rsilvaj.checkout.domain.model.Checkout;
import com.rsilvaj.checkout.domain.port.out.CheckoutConsumerPort;
import org.springframework.stereotype.Component;

@Component
public class DummyCheckoutConsumer implements CheckoutConsumerPort {

    @Override
    public void consume(Checkout checkout) {
        // do nothing now
    }
}
