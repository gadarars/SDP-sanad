package com.sanad.model.payment.gateway;

import java.math.BigDecimal;

/**
 * ADAPTER PATTERN (Target): the one interface the app charges and refunds through, whatever the gateway.
 * Each gateway's own client is wrapped by an adapter that implements this interface.
 */
public interface PaymentGateway {

    /** The gateway's display name, also stored on the payment, e.g. "Card". */
    String getName();

    /** Caption of the account the payer types in, e.g. "Card number". */
    String accountLabel();

    /** Caption of the expiry field, or null when the gateway needs none. */
    default String expiryLabel() {
        return null;
    }

    /** Caption of the secret field (CVV, PIN), or null when the gateway needs none. */
    default String secretLabel() {
        return null;
    }

    /** Charges {@code amount} EGP. A refused charge comes back as a failed result, not an exception. */
    GatewayResult charge(BigDecimal amount, PaymentDetails details);

    /** Gives back {@code amount} EGP of the charge the gateway knows as {@code reference}. */
    GatewayResult refund(String reference, BigDecimal amount);

    /** The last 4 digits of the card in {@code details}, or null when the gateway takes no card. */
    default String cardLast4(PaymentDetails details) {
        return null;
    }
}
