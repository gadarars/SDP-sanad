package com.sanad.model.payment.gateway;

/**
 * ADAPTER PATTERN: what PaymentGateway answers, whatever the gateway's own reply looks like.
 * {@code reference} is the gateway's id for the charge or refund, null when it failed.
 */
public record GatewayResult(boolean success, String reference, String message) {

    public static GatewayResult ok(String reference, String message) {
        return new GatewayResult(true, reference, message);
    }

    public static GatewayResult failed(String message) {
        return new GatewayResult(false, null, message);
    }
}
