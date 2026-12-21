package com.sanad.model.checkout;

import com.sanad.db.DatabaseConnection;
import com.sanad.model.document.DonationReceipt;
import com.sanad.model.donation.Donation;
import com.sanad.model.donation.DonationComponent;
import com.sanad.model.donation.DonationRepository;
import com.sanad.model.notification.EmailSender;
import com.sanad.model.notification.NotificationSender;
import com.sanad.model.notification.NotificationSenders;
import com.sanad.model.notification.Notifier;
import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentInput;
import com.sanad.model.payment.PaymentRepository;
import com.sanad.model.payment.gateway.PaymentGateway;
import com.sanad.model.payment.gateway.PaymentGateways;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;
import org.jdbi.v3.core.Jdbi;

import java.time.LocalDate;
import java.util.List;

/**
 * FACADE PATTERN (Facade): one simple interface for paying online, with one method per kind of checkout.
 * It hides the payment, donation, document and notification subsystems.
 */
public class CheckoutFacade {
    private final Jdbi jdbi = DatabaseConnection.getInstance().getJdbi();
    private final DonationRepository donations = jdbi.onDemand(DonationRepository.class);
    private final PaymentRepository payments = jdbi.onDemand(PaymentRepository.class);
    private final UserRepository users = jdbi.onDemand(UserRepository.class);
    private final Notifier notifier = new Notifier(new EmailSender());

    /** Names of the gateways a checkout can be paid through. */
    public List<String> getGateways() {
        return PaymentGateways.all().stream().map(PaymentGateway::getName).toList();
    }

    /**
     * Charges {@code total}, saves the donation with its payment, notifies the donor and returns the receipt.
     * A refused charge throws with the gateway's message and saves nothing.
     */
    public DonationReceipt donate(Donation donation, DonationComponent total, PaymentInput input) {
        Payment payment = donation.getDonationMethod().pay(total.cost(), input);
        save(donation, payment);
        DonationReceipt receipt = new DonationReceipt(donation, total, payment);
        notifyDonor(donation, payment);
        return receipt;
    }

    /** Saves a new or changed donation and its payment in one transaction; if that fails the charge is given back. */
    private void save(Donation donation, Payment payment) {
        try {
            // the repositories join the transaction: Jdbi hands them the handle this thread already has open
            jdbi.useTransaction(h -> {
                if (donation.getId() == 0) donation.setId(donations.add(donation, LocalDate.now()));
                else donations.update(donation);
                payment.setDonationId(donation.getId());
                payments.add(payment);
            });
        } catch (RuntimeException e) {
            PaymentGateways.byName(payment.getGateway()).refund(payment.getGatewayReference(), payment.getAmount());
            throw e;
        }
    }

    /** Skips a donor with no account, email or phone. */
    private void notifyDonor(Donation donation, Payment payment) {
        if (donation.getUserId() == null) return;
        try {
            User donor = users.findById(donation.getUserId()).orElseThrow();
            NotificationSender sender = NotificationSenders.forUser(donor);
            if (sender == null) return;
            notifier.setSender(sender);
            notifier.send(donor, "Thank you for donation #" + donation.getId() + ". " + payment.describe());
        } catch (RuntimeException e) {
            // the donation is already paid and saved, so it stands without its notification
        }
    }
}
