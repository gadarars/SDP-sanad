package com.sanad.model.payment.gateway;

import java.math.BigDecimal;

/**
 * ADAPTER PATTERN (Target): the one interface the app charges and refunds through, whatever the gateway.
 * Each gateway's own client is wrapped by an adapter that implements this interface.
 */
public interface PaymentGateway {

    /** The gateway's display name, also stored on the payment, e.g. "Card". */
    String getName();

    /** Charges {@code amount} EGP. A refused charge comes back as a failed result, not an exception. */
    GatewayResult charge(BigDecimal amount, PaymentDetails details);

    /** Gives back {@code amount} EGP of the charge the gateway knows as {@code reference}. */
    GatewayResult refund(String reference, BigDecimal amount);
}
