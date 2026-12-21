package com.sanad.model.payment.gateway;

import java.math.BigDecimal;

/**
 * ADAPTER PATTERN (Adapter): lets the app charge through MobileWalletClient as a PaymentGateway.
 * It turns pounds into piastres, the numeric transaction id into a reference and a WalletException into a
 * failed GatewayResult.
 */
public class MobileWalletAdapter implements PaymentGateway {
    private final MobileWalletClient wallet;

    public MobileWalletAdapter(MobileWalletClient wallet) {
        this.wallet = wallet;
    }

    @Override
    public String getName() {
        return "Mobile wallet";
    }

    @Override
    public String accountLabel() {
        return "Wallet number";
    }

    @Override
    public String secretLabel() {
        return "Wallet PIN";
    }

    @Override
    public GatewayResult charge(BigDecimal amount, PaymentDetails details) {
        try {
            int piastres = amount.movePointRight(2).intValueExact();
            return GatewayResult.ok(String.valueOf(wallet.transfer(details.account(), details.secret(), piastres)),
                    "Paid from the mobile wallet");
        } catch (ArithmeticException e) {
            return GatewayResult.failed("Amount is too large for a mobile wallet");
        } catch (MobileWalletClient.WalletException e) {
            return GatewayResult.failed(e.getMessage());
        }
    }

    @Override
    public GatewayResult refund(String reference, BigDecimal amount) {
        try {
            return GatewayResult.ok(String.valueOf(wallet.reverse(Long.parseLong(reference))), "Wallet transfer reversed");
        } catch (NumberFormatException e) {
            return GatewayResult.failed("Unknown wallet transaction");
        } catch (MobileWalletClient.WalletException e) {
            return GatewayResult.failed(e.getMessage());
        }
    }
}
