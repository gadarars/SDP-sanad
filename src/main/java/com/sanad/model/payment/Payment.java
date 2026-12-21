package com.sanad.model.payment;

import org.jdbi.v3.core.mapper.reflect.JdbiConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MODEL: one payment taken for a donation or an event registration.
 * Of a card it keeps only the last 4 digits; the full number and the CVV are never stored.
 */
public class Payment {
    public static final String ONLINE = "ONLINE", CHEQUE = "CHECK";

    private int id;
    private Integer donationId;
    private Integer registrationId;
    private Integer userId;
    private String payer;
    private String eventName;
    private BigDecimal amount;
    private String method;
    private PaymentStatus status;
    private String gateway;
    private String gatewayReference;
    private String refundReference;
    private String cardLast4;
    private String chequeNumber;
    private String bank;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Builds a payment from a stored row. */
    @JdbiConstructor
    public Payment(int id, Integer donationId, Integer registrationId, Integer userId, String payer, String eventName,
                   BigDecimal amount, String method, PaymentStatus status, String gateway, String gatewayReference,
                   String refundReference, String cardLast4, String chequeNumber, String bank,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.donationId = donationId;
        this.registrationId = registrationId;
        this.userId = userId;
        this.payer = payer;
        this.eventName = eventName;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.gateway = gateway;
        this.gatewayReference = gatewayReference;
        this.refundReference = refundReference;
        this.cardLast4 = cardLast4;
        this.chequeNumber = chequeNumber;
        this.bank = bank;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** A payment charged through {@code gateway}; it is saved once it is linked to what it pays for. */
    public static Payment online(BigDecimal amount, String gateway, String reference, String cardLast4) {
        LocalDateTime now = LocalDateTime.now();
        return new Payment(0, null, null, null, null, null, amount, ONLINE, PaymentStatus.PAID, gateway, reference,
                null, cardLast4, null, null, now, now);
    }

    /** A cheque waiting to clear. */
    public static Payment cheque(BigDecimal amount, String chequeNumber, String bank) {
        LocalDateTime now = LocalDateTime.now();
        return new Payment(0, null, null, null, null, null, amount, CHEQUE, PaymentStatus.PENDING, null, null,
                null, null, chequeNumber, bank, now, now);
    }

    public int getId() {
        return id;
    }

    public Integer getDonationId() {
        return donationId;
    }

    public void setDonationId(Integer donationId) {
        this.donationId = donationId;
    }

    public Integer getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Integer registrationId) {
        this.registrationId = registrationId;
    }

    /** The user who paid, from the donation or registration; null for a donor without an account. */
    public Integer getUserId() {
        return userId;
    }

    public String getPayer() {
        return payer;
    }

    /** What the payment is for, e.g. "Donation #4" or "Event: Charity run". */
    public String getPaysFor() {
        if (donationId != null) return "Donation #" + donationId;
        if (registrationId != null) return "Event: " + eventName;
        return "";
    }

    public BigDecimal getAmount() {
        return amount;
    }

    /** ONLINE or CHECK, the same codes as the donation methods. */
    public String getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getGateway() {
        return gateway;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public String getRefundReference() {
        return refundReference;
    }

    public String getCardLast4() {
        return cardLast4;
    }

    public String getChequeNumber() {
        return chequeNumber;
    }

    public String getBank() {
        return bank;
    }

    /** The cheque number and bank, e.g. "#1042, Banque Misr"; null for an online payment. */
    public String getCheque() {
        return chequeNumber == null ? null : "#" + chequeNumber + ", " + bank;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public boolean isCheque() {
        return CHEQUE.equals(method);
    }

    /** True for a cheque that has neither cleared nor bounced yet. */
    public boolean isPendingCheque() {
        return isCheque() && status == PaymentStatus.PENDING;
    }

    /** One line for a receipt, e.g. "Paid EGP 500.00 by Card, reference A1B2C3 (card ending 4242)". */
    public String describe() {
        String how = isCheque() ? "cheque " + getCheque() : gateway + ", reference " + gatewayReference
                + (cardLast4 == null ? "" : " (card ending " + cardLast4 + ")");
        String sum = String.format("EGP %,.2f", amount);
        return switch (status) {
            case PENDING -> "Payment of " + sum + " by " + how + " is pending clearance";
            case PAID -> "Paid " + sum + " by " + how;
            case FAILED -> "Payment of " + sum + " by " + how + " failed" + (isCheque() ? ": the cheque bounced" : "");
            case REFUNDED -> "REFUNDED: " + sum + " paid by " + how + " was given back"
                    + (refundReference == null ? "" : ", refund reference " + refundReference);
        };
    }
}
