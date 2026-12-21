package com.sanad.model.payment.gateway;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ADAPTER PATTERN: every gateway the app can charge through, each one its own client wrapped in its adapter.
 * A new gateway is a new client and adapter, one line here and its field captions in CheckoutDialog.
 */
public final class PaymentGateways {

    private static final Map<String, PaymentGateway> GATEWAYS = new LinkedHashMap<>();

    static {
        register(new CardAdapter(new CardProcessor()));
        register(new FawryAdapter(new FawryClient()));
        register(new MobileWalletAdapter(new MobileWalletClient()));
    }

    private PaymentGateways() {
    }

    private static void register(PaymentGateway g) {
        GATEWAYS.put(g.getName(), g);
    }

    /** All gateways in registration order (for the dropdown). */
    public static List<PaymentGateway> all() {
        return List.copyOf(GATEWAYS.values());
    }

    /** Looks up a gateway by the name stored on a payment, e.g. "Fawry". */
    public static PaymentGateway byName(String name) {
        PaymentGateway g = GATEWAYS.get(name);
        if (g == null) throw new IllegalArgumentException("Unknown payment gateway: " + name);
        return g;
    }
}
