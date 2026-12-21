package com.sanad.model.payment.gateway;

/**
 * ADAPTER PATTERN: what the payer typed in. Each gateway reads the fields it asks for:
 * {@code account} is the card, Fawry or wallet number, {@code expiry} the card's MM/YY and {@code secret} the CVV or PIN.
 * Never stored; toString() hides the account and the secret.
 */
public record PaymentDetails(String account, String expiry, String secret) {

    public PaymentDetails {
        account = strip(account);
        expiry = strip(expiry);
        secret = strip(secret);
    }

    private static String strip(String s) {
        return s == null ? "" : s.replaceAll("[\\s-]", "");
    }

    @Override
    public String toString() {
        return "PaymentDetails[account=****, expiry=" + expiry + ", secret=****]";
    }
}
