package com.sanad.model.payment.gateway;

import java.util.concurrent.atomic.AtomicLong;

/**
 * ADAPTER PATTERN (Adaptee): a simulated Fawry client with its own API, which the app cannot change.
 * It takes amounts as doubles and replies with one "status|text" line instead of an object. There is no real Fawry
 * account: any 8-digit payment code is accepted, up to EGP 30,000 per payment.
 */
public class FawryClient {
    public static final String OK = "200", WRONG_CODE = "422", OVER_LIMIT = "402", NOT_FOUND = "404";
    private static final double LIMIT = 30_000;

    private final AtomicLong lastReference = new AtomicLong(System.currentTimeMillis() % 10_000_000);

    /** Pays the bill behind {@code paymentCode}; replies "200|FWY..." or an error status with its reason. */
    public String payByCode(String merchantCode, String paymentCode, double amount) {
        if (paymentCode == null || !paymentCode.matches("\\d{8}")) return WRONG_CODE + "|Wrong Fawry code";
        if (amount <= 0) return WRONG_CODE + "|Invalid amount";
        if (amount > LIMIT) return OVER_LIMIT + "|Fawry takes at most EGP 30,000 per payment";
        return OK + "|FWY" + lastReference.incrementAndGet();
    }

    /** Cancels a payment and returns the money; replies "200|FWYR..." or "404|..." for an unknown reference. */
    public String cancelPayment(String merchantCode, String fawryReference) {
        if (fawryReference == null || !fawryReference.startsWith("FWY")) return NOT_FOUND + "|Unknown Fawry reference";
        return OK + "|FWYR" + fawryReference.substring(3);
    }
}
