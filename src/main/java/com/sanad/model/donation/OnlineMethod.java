package com.sanad.model.donation;

import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentInput;
import com.sanad.model.payment.gateway.GatewayResult;
import com.sanad.model.payment.gateway.PaymentGateway;
import com.sanad.model.payment.gateway.PaymentGateways;

import java.math.BigDecimal;

/**
 * STRATEGY PATTERN (Concrete Strategy): online donation via payment gateway.
 * ADAPTER PATTERN (Client): charges only through PaymentGateway, never through a gateway's own client.
 */
public class OnlineMethod implements DonationMethod {

    @Override
    public String getName() {
        return "ONLINE";
    }

    @Override
    public String getLabel() {
        return "Online payment";
    }

    @Override
    public String process(Donation donation) {
        return "Online payment of EGP " + donation.getAmount()
                + " processed via payment gateway";
    }

    @Override
    public Payment pay(BigDecimal amount, PaymentInput input) {
        if (input.gateway() == null) throw new IllegalArgumentException("Pick a payment gateway");
        PaymentGateway gateway = PaymentGateways.byName(input.gateway());
        GatewayResult result = gateway.charge(amount, input.details());
        if (!result.success()) throw new IllegalStateException(gateway.getName() + " refused the payment: " + result.message());
        return Payment.online(amount, gateway.getName(), result.reference(), result.cardLast4());
    }
}
