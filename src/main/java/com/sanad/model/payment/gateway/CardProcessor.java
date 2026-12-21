package com.sanad.model.payment.gateway;

import java.time.YearMonth;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ADAPTER PATTERN (Adaptee): a simulated card processor with its own API, which the app cannot change.
 * It counts money in piastres and answers with an Authorization. There is no real bank: a card is approved when its
 * number passes the Luhn check, it has not expired and its CVV has 3 or 4 digits, except cards ending in 0002, which
 * the bank always declines.
 */
public class CardProcessor {
    private static final String DECLINED_SUFFIX = "0002";

    private final AtomicLong lastCode = new AtomicLong(System.currentTimeMillis() % 1_000_000);

    /** The processor's reply: approved with an authorization code, or declined with the reason. */
    public record Authorization(boolean approved, String authCode, String declineReason) {
    }

    public Authorization authorize(String pan, int expiryMonth, int expiryYear, String cvv, long amountInPiastres) {
        if (pan == null || !pan.matches("\\d{13,19}") || !passesLuhn(pan))
            return new Authorization(false, null, "Invalid card number");
        if (expiryMonth < 1 || expiryMonth > 12) return new Authorization(false, null, "Invalid expiry date");
        if (YearMonth.of(expiryYear, expiryMonth).isBefore(YearMonth.now()))
            return new Authorization(false, null, "Card expired");
        if (cvv == null || !cvv.matches("\\d{3,4}")) return new Authorization(false, null, "Invalid CVV");
        if (amountInPiastres <= 0) return new Authorization(false, null, "Invalid amount");
        if (pan.endsWith(DECLINED_SUFFIX)) return new Authorization(false, null, "Card declined by the bank");
        return new Authorization(true, "AUTH" + lastCode.incrementAndGet(), null);
    }

    /** Gives back an authorized amount; false when the code is not one of this processor's. */
    public boolean reverse(String authCode, long amountInPiastres) {
        return authCode != null && authCode.startsWith("AUTH") && amountInPiastres > 0;
    }

    private static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean twice = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (twice && (d *= 2) > 9) d -= 9;
            sum += d;
            twice = !twice;
        }
        return sum % 10 == 0;
    }
}
