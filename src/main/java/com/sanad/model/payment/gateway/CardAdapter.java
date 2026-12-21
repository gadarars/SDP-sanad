package com.sanad.model.payment.gateway;

import java.math.BigDecimal;

/**
 * ADAPTER PATTERN (Adapter): lets the app charge cards through CardProcessor as a PaymentGateway.
 * It splits the MM/YY expiry, turns pounds into piastres and the processor's Authorization into a GatewayResult.
 */
public class CardAdapter implements PaymentGateway {
    private final CardProcessor processor;

    public CardAdapter(CardProcessor processor) {
        this.processor = processor;
    }

    @Override
    public String getName() {
        return "Card";
    }

    @Override
    public String accountLabel() {
        return "Card number";
    }

    @Override
    public String expiryLabel() {
        return "Expiry (MM/YY)";
    }

    @Override
    public String secretLabel() {
        return "CVV";
    }

    @Override
    public GatewayResult charge(BigDecimal amount, PaymentDetails details) {
        String[] expiry = details.expiry().split("/");
        if (expiry.length != 2 || !expiry[0].matches("\\d{1,2}") || !expiry[1].matches("\\d{2}"))
            return GatewayResult.failed("Expiry must be written MM/YY");
        CardProcessor.Authorization auth = processor.authorize(details.account(), Integer.parseInt(expiry[0]),
                2000 + Integer.parseInt(expiry[1]), details.secret(), piastres(amount));
        if (!auth.approved()) return GatewayResult.failed(auth.declineReason());
        return GatewayResult.ok(auth.authCode(), "Card payment approved");
    }

    /** The processor only answers yes or no, so a card refund has no reference of its own. */
    @Override
    public GatewayResult refund(String reference, BigDecimal amount) {
        if (!processor.reverse(reference, piastres(amount))) return GatewayResult.failed("The card processor refused the refund");
        return GatewayResult.ok(null, "Card payment reversed");
    }

    @Override
    public String cardLast4(PaymentDetails details) {
        String pan = details.account();
        return pan.length() < 4 ? null : pan.substring(pan.length() - 4);
    }

    private static long piastres(BigDecimal amount) {
        return amount.movePointRight(2).longValueExact();
    }
}
