package com.sanad.model.donation;

import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentInput;

import java.math.BigDecimal;

/**
 * STRATEGY PATTERN (Concrete Strategy): donation by cheque.
 */
public class CheckMethod implements DonationMethod {

    @Override
    public String getName() {
        return "CHECK";
    }

    @Override
    public String getLabel() {
        return "Cheque";
    }

    @Override
    public String process(Donation donation) {
        return "Cheque for EGP " + donation.getAmount()
                + " recorded — pending clearance";
    }

    /** The cheque is recorded as pending until staff mark it cleared or bounced. */
    @Override
    public Payment pay(BigDecimal amount, PaymentInput input) {
        String number = input.chequeNumber() == null ? "" : input.chequeNumber().strip();
        String bank = input.bank() == null ? "" : input.bank().strip();
        if (!number.matches("\\d{1,20}")) throw new IllegalArgumentException("Cheque number must be 1 to 20 digits");
        if (bank.isEmpty()) throw new IllegalArgumentException("Bank is required for a cheque");
        if (bank.length() > 100) throw new IllegalArgumentException("Bank can be at most 100 characters");
        return Payment.cheque(amount, number, bank);
    }
}
