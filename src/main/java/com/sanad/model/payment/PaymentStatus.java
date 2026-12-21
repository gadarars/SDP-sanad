package com.sanad.model.payment;

/**
 * MODEL: where a payment stands. A cheque starts PENDING and becomes PAID when it clears or FAILED when it bounces.
 */
public enum PaymentStatus {
    PENDING, PAID, FAILED, REFUNDED
}
