package com.rsilvaj.checkout.config;

import com.rsilvaj.checkout.domain.port.out.CheckoutConsumerPort;
import com.rsilvaj.checkout.domain.port.out.CheckoutRepositoryPort;
import com.rsilvaj.checkout.domain.service.CheckoutService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfig {

    @Bean
    public CheckoutService checkoutService(CheckoutRepositoryPort checkoutRepositoryPort,
                                           CheckoutConsumerPort checkoutConsumerPort) {
        return new CheckoutService(checkoutRepositoryPort, checkoutConsumerPort);
    }

}
