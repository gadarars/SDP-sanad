package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.document.DonationReceipt;
import com.sanad.model.document.TaxDocument;
import com.sanad.model.donation.*;
import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentInput;
import com.sanad.model.payment.PaymentRepository;
import com.sanad.model.payment.gateway.PaymentGateway;
import com.sanad.model.payment.gateway.PaymentGateways;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;
import com.sanad.model.user.UserType;
import org.jdbi.v3.core.Handle;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * CONTROLLER: validates input from the view and calls the repository.
 * STRATEGY: the donation's method takes its own kind of payment (online charge, cheque or none).
 */
public class DonationController {

    /** Largest amount the DECIMAL(10,2) column holds. */
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999.99");

    /** Staff see every donation; a donor sees only their own. */
    public List<Donation> getAll() {
        if (Session.getInstance().managesAllRecords()) return repo().findAll();
        return repo().findByUserId(Session.getInstance().getCurrentUser().getId());
    }

    /** All donations from the same donor: by linked user, else by donor name. */
    public List<Donation> getHistory(Donation d) {
        if (d.getUserId() != null) return repo().findByUserId(d.getUserId());
        return getAll().stream()
                .filter(x -> x.getUserId() == null && x.getDonorName().equalsIgnoreCase(d.getDonorName()))
                .toList();
    }

    /** Total given across {@code donations}, add-ons included; refunds and cheques that have not cleared do not count. */
    public BigDecimal total(List<Donation> donations) {
        return received(donations).stream().map(d -> decorate(d).cost()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Users with the DONOR role; a donor can only pick themselves. */
    public List<User> getDonors() {
        User me = Session.getInstance().getCurrentUser();
        if (!me.managesAllRecords()) return List.of(me);
        return userRepo().findAll().stream()
                .filter(u -> u.getType() == UserType.DONOR)
                .toList();
    }

    public boolean choosesDonor() {
        return Session.getInstance().managesAllRecords();
    }

    /** The gateways an online donation can be paid through. */
    public List<PaymentGateway> getGateways() {
        return PaymentGateways.all();
    }

    /**
     * Takes the payment first, then saves the donation with it. If the payment is refused nothing is saved.
     */
    public void add(Integer userId, String donorName, BigDecimal amount, DonationMethod method, List<AddOn> addOns,
                    PaymentInput payment) {
        check(donorName, amount, method);
        Donation d = new Donation(0, userId, donorName.strip(), amount, method, addOns);
        ownedByCurrentDonor(d);
        Payment p = method.pay(decorate(d).cost(), payment);
        saveWithPayment(p, h -> h.attach(DonationRepository.class).add(d, LocalDate.now()));
    }

    /**
     * STRATEGY: the stored donation switches to the chosen method at runtime.
     * Once a donation has a payment its amount, method and add-ons are fixed; until then, switching the method takes
     * the new method's payment.
     */
    public void update(int id, Integer userId, String donorName, BigDecimal amount, DonationMethod method,
                       List<AddOn> addOns, PaymentInput payment) {
        check(donorName, amount, method);
        Donation d = find(id);
        boolean newMethod = !d.getMethod().equals(method.getName());
        boolean repriced = d.getAmount().compareTo(amount) != 0 || !d.getAddOns().equals(addOns);
        if ((newMethod || repriced) && hasPayment(id))
            throw new IllegalArgumentException("This donation already has a payment, so its amount, method and add-ons "
                    + "cannot change. Record a new donation instead.");
        d.setUserId(userId);
        d.setDonorName(donorName.strip());
        d.setAmount(amount);
        d.setDonationMethod(method);
        d.setAddOns(addOns);
        ownedByCurrentDonor(d);
        Payment p = newMethod ? method.pay(decorate(d).cost(), payment) : null;
        saveWithPayment(p, h -> {
            h.attach(DonationRepository.class).update(d);
            return id;
        });
    }

    /** A donation with a payment, whatever its status, is kept together with the payment. */
    public void delete(int id) {
        find(id);
        if (hasPayment(id))
            throw new IllegalArgumentException("This donation has a payment on record, so it cannot be deleted.");
        repo().delete(id);
    }

    private static boolean hasPayment(int donationId) {
        return !paymentRepo().findByDonation(donationId).isEmpty();
    }

    /** DECORATOR: wraps the donation in each chosen add-on, in order. */
    public DonationComponent decorate(Donation d) {
        DonationComponent donation = d;
        for (AddOn addOn : d.getAddOns()) {
            donation = addOn.wrap(donation);
        }
        return donation;
    }

    /** The decorated total of a donation that is not saved yet. */
    public DonationComponent preview(BigDecimal amount, List<AddOn> addOns) {
        return decorate(new Donation(0, null, "", amount, null, addOns));
    }

    /** TEMPLATE METHOD: the receipt for a saved donation, its add-ons and its latest payment. */
    public DonationReceipt receipt(Donation d) {
        Payment latest = paymentRepo().findByDonation(d.getId()).stream().findFirst().orElse(null);
        return new DonationReceipt(d, decorate(d), latest);
    }

    /** TEMPLATE METHOD: the donor's donations recorded in {@code year} whose money was received, with the total. */
    public TaxDocument taxDocument(Donation d, String year) {
        int y;
        try {
            y = Integer.parseInt(year.strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Year must be a number");
        }
        Set<Integer> inYear = repo().findInYear(y).stream().map(Donation::getId).collect(Collectors.toSet());
        List<Donation> donations = received(getHistory(d)).stream().filter(x -> inYear.contains(x.getId())).toList();
        if (donations.isEmpty()) throw new IllegalArgumentException(d.getDonorName() + " has no donations to declare in " + y);
        return new TaxDocument(d.getDonorName(), y, donations);
    }

    /** Leaves out donations that were refunded or whose cheque is pending or bounced. */
    private static List<Donation> received(List<Donation> donations) {
        Set<Integer> unreceived = paymentRepo().findUnreceivedDonationIds();
        return donations.stream().filter(d -> !unreceived.contains(d.getId())).toList();
    }

    /**
     * Runs {@code write}, which saves the donation and returns its id, and saves the new payment {@code p} (if any)
     * with it in one transaction. A charge that could not be saved is given back through its gateway.
     */
    private static void saveWithPayment(Payment p, ToIntFunction<Handle> write) {
        try {
            DatabaseConnection.getInstance().getJdbi().useTransaction(h -> {
                int donationId = write.applyAsInt(h);
                if (p == null) return;
                p.setDonationId(donationId);
                h.attach(PaymentRepository.class).add(p);
            });
        } catch (RuntimeException e) {
            if (p != null) PaymentController.giveBack(p);
            throw e;
        }
    }

    /** A donor's donations are always linked to their own account. */
    private static void ownedByCurrentDonor(Donation d) {
        User me = Session.getInstance().getCurrentUser();
        if (me.managesAllRecords()) return;
        d.setUserId(me.getId());
        d.setDonorName(me.getUsername());
    }

    private static Donation find(int id) {
        Donation d = repo().findById(id).orElseThrow(() -> new IllegalArgumentException("Donation not found"));
        Session.getInstance().requireOwner(d.getUserId());
        return d;
    }

    private void check(String donorName, BigDecimal amount, DonationMethod method) {
        if (donorName == null || donorName.isBlank()) throw new IllegalArgumentException("Donor is required");
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Amount can have at most 2 decimal places");
        if (amount.compareTo(MAX_AMOUNT) > 0) throw new IllegalArgumentException("Amount must be at most 99,999,999.99");
        if (method == null) throw new IllegalArgumentException("Method is required");
    }

    private static DonationRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(DonationRepository.class);
    }

    private static PaymentRepository paymentRepo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(PaymentRepository.class);
    }

    private static UserRepository userRepo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(UserRepository.class);
    }
}
