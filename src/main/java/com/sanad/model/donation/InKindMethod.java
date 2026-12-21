package com.sanad.model.donation;

import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentInput;

import java.math.BigDecimal;

/**
 * STRATEGY PATTERN (Concrete Strategy): in-kind donation (goods or services).
 */
public class InKindMethod implements DonationMethod {

    @Override
    public String getName() {
        return "IN_KIND";
    }

    @Override
    public String getLabel() {
        return "In-kind (goods/services)";
    }

    @Override
    public String process(Donation donation) {
        return "In-kind donation valued at EGP " + donation.getAmount()
                + " — items catalogued for distribution";
    }

    /** Goods and services are not paid for, so no payment is recorded. */
    @Override
    public Payment pay(BigDecimal amount, PaymentInput input) {
        return null;
    }
}
