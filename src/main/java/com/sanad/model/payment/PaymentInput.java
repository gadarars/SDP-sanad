package com.sanad.model.payment;

import com.sanad.model.payment.gateway.PaymentDetails;

/**
 * MODEL: the payment part of a form. An online payment uses the gateway's name and details, a cheque the number and bank.
 */
public record PaymentInput(String gateway, PaymentDetails details, String chequeNumber, String bank) {

    /** No payment details, e.g. for an in-kind donation. */
    public static PaymentInput none() {
        return new PaymentInput(null, new PaymentDetails(null, null, null), null, null);
    }
}
