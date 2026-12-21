package com.sanad.model.payment.gateway;

import java.math.BigDecimal;

/**
 * ADAPTER PATTERN (Adapter): lets the app charge through FawryClient as a PaymentGateway.
 * It adds the merchant code Fawry needs and splits Fawry's "status|text" reply into a GatewayResult.
 */
public class FawryAdapter implements PaymentGateway {
    private static final String MERCHANT_CODE = "SANAD-NPO";

    private final FawryClient fawry;

    public FawryAdapter(FawryClient fawry) {
        this.fawry = fawry;
    }

    @Override
    public String getName() {
        return "Fawry";
    }

    @Override
    public String accountLabel() {
        return "Fawry payment code";
    }

    @Override
    public GatewayResult charge(BigDecimal amount, PaymentDetails details) {
        return toResult(fawry.payByCode(MERCHANT_CODE, details.account(), amount.doubleValue()), "Paid through Fawry");
    }

    @Override
    public GatewayResult refund(String reference, BigDecimal amount) {
        return toResult(fawry.cancelPayment(MERCHANT_CODE, reference), "Fawry payment cancelled");
    }

    private static GatewayResult toResult(String reply, String okMessage) {
        String[] parts = reply.split("\\|", 2);
        if (!FawryClient.OK.equals(parts[0])) return GatewayResult.failed(parts[1]);
        return GatewayResult.ok(parts[1], okMessage);
    }
}
