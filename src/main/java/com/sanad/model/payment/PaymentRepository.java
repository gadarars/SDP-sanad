package com.sanad.model.payment;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** MODEL: database access for payments. Payments are never deleted, only refunded. */
@RegisterConstructorMapper(Payment.class)
public interface PaymentRepository {

    String SELECT = "SELECT p.id, p.donation_id, p.registration_id, COALESCE(d.user_id, r.user_id) AS user_id, "
            + "COALESCE(u.username, d.donor_name) AS payer, e.name AS event_name, p.amount, p.method, p.status, "
            + "p.gateway, p.gateway_reference, p.refund_reference, p.card_last4, p.cheque_number, p.bank, "
            + "p.created_at, p.updated_at FROM payments p "
            + "LEFT JOIN donations d ON d.id = p.donation_id "
            + "LEFT JOIN event_registrations r ON r.id = p.registration_id "
            + "LEFT JOIN events e ON e.id = r.event_id "
            + "LEFT JOIN users u ON u.id = COALESCE(d.user_id, r.user_id) ";

    @SqlUpdate("INSERT INTO payments(donation_id, registration_id, amount, method, status, gateway, gateway_reference, "
            + "card_last4, cheque_number, bank, created_at, updated_at) VALUES(:donationId, :registrationId, :amount, "
            + ":method, :status, :gateway, :gatewayReference, :cardLast4, :chequeNumber, :bank, :createdAt, :updatedAt)")
    void add(@BindBean Payment p);

    @SqlQuery(SELECT + "ORDER BY p.id DESC")
    List<Payment> findAll();

    @SqlQuery(SELECT + "WHERE COALESCE(d.user_id, r.user_id) = :userId ORDER BY p.id DESC")
    List<Payment> findByUserId(int userId);

    @SqlQuery(SELECT + "WHERE p.id = :id")
    Optional<Payment> findById(int id);

    /** The donation's payments, newest first. */
    @SqlQuery(SELECT + "WHERE p.donation_id = :donationId ORDER BY p.id DESC")
    List<Payment> findByDonation(int donationId);

    /** The registration's payments, newest first. */
    @SqlQuery(SELECT + "WHERE p.registration_id = :registrationId ORDER BY p.id DESC")
    List<Payment> findByRegistration(int registrationId);

    /** True when any registration for the event has a payment, which keeps the event from being deleted. */
    @SqlQuery("SELECT EXISTS(SELECT 1 FROM payments p JOIN event_registrations r ON r.id = p.registration_id "
            + "WHERE r.event_id = :eventId)")
    boolean existsForEvent(int eventId);

    /** Donations whose money the organization does not hold: refunded, or by a cheque that is pending or bounced. */
    @SqlQuery("SELECT donation_id FROM payments WHERE donation_id IS NOT NULL AND status <> 'PAID'")
    Set<Integer> findUnreceivedDonationIds();

    @SqlUpdate("UPDATE payments SET status = :status, updated_at = :updatedAt WHERE id = :id")
    void updateStatus(int id, PaymentStatus status, LocalDateTime updatedAt);

    @SqlUpdate("UPDATE payments SET status = 'REFUNDED', refund_reference = :refundReference, updated_at = :updatedAt "
            + "WHERE id = :id")
    void refund(int id, String refundReference, LocalDateTime updatedAt);
}
