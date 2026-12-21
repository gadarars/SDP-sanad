package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentRepository;
import com.sanad.model.payment.PaymentStatus;
import com.sanad.model.payment.gateway.GatewayResult;
import com.sanad.model.payment.gateway.PaymentGateways;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CONTROLLER: lists payments, refunds them and clears or bounces cheques.
 * ADAPTER PATTERN (Client): refunds only through PaymentGateway, never through a gateway's own client.
 */
public class PaymentController {

    /** Staff see every payment; a donor sees only their own. */
    public List<Payment> getAll() {
        if (Session.getInstance().managesAllRecords()) return repo().findAll();
        return repo().findByUserId(Session.getInstance().getCurrentUser().getId());
    }

    public boolean canManage() {
        return Session.getInstance().managesAllRecords();
    }

    /** Gives a paid payment back: online through its gateway, a cheque by marking it refunded. */
    public void refund(Payment payment) {
        Session.getInstance().requireManager();
        Payment p = find(payment.getId());
        if (p.getStatus() != PaymentStatus.PAID) throw new IllegalArgumentException("Only a paid payment can be refunded");
        String reference = null;
        if (p.getGateway() != null) {
            GatewayResult result = PaymentGateways.byName(p.getGateway()).refund(p.getGatewayReference(), p.getAmount());
            if (!result.success())
                throw new IllegalStateException(p.getGateway() + " refused the refund: " + result.message());
            reference = result.reference();
        }
        repo().refund(p.getId(), reference, LocalDateTime.now());
    }

    public void markCleared(Payment payment) {
        settleCheque(payment, PaymentStatus.PAID);
    }

    public void markBounced(Payment payment) {
        settleCheque(payment, PaymentStatus.FAILED);
    }

    /** Gives back a charge that was taken but could not be saved, so the payer is not charged for nothing. */
    static void giveBack(Payment p) {
        if (p.getGateway() != null) PaymentGateways.byName(p.getGateway()).refund(p.getGatewayReference(), p.getAmount());
    }

    private static void settleCheque(Payment payment, PaymentStatus status) {
        Session.getInstance().requireManager();
        Payment p = find(payment.getId());
        if (!p.isPendingCheque()) throw new IllegalArgumentException("Only a pending cheque can be marked cleared or bounced");
        repo().updateStatus(p.getId(), status, LocalDateTime.now());
    }

    private static Payment find(int id) {
        return repo().findById(id).orElseThrow(() -> new IllegalArgumentException("Payment not found"));
    }

    private static PaymentRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(PaymentRepository.class);
    }
}
