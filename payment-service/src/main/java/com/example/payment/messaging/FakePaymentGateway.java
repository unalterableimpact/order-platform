package com.example.payment.messaging;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class FakePaymentGateway {

    /** Declines amounts ending in .13 so failures can be tested. */
    public boolean charge(BigDecimal amount) {
        return amount.remainder(BigDecimal.ONE).compareTo(new BigDecimal("0.13")) != 0;
    }
}