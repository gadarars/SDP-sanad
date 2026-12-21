package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.checkout.CheckoutFacade;
import com.sanad.model.document.DonationReceipt;
import com.sanad.model.document.GeneratedDocument;
import com.sanad.model.document.TaxDocument;
import com.sanad.model.donation.*;
import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentInput;
import com.sanad.model.payment.PaymentRepository;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;
import com.sanad.model.user.UserType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * CONTROLLER: validates input from the view and calls the repository.
 * FACADE PATTERN (Client): an online donation is paid, saved, receipted and notified only through CheckoutFacade.
 * STRATEGY: the donation's method takes its own kind of payment (online charge, cheque or none).
 */
public class DonationController {

    /** Largest amount the DECIMAL(10,2) column holds. */
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999.99");

    private final CheckoutFacade checkout = new CheckoutFacade();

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

    /** Names of the gateways an online donation can be paid through. */
    public List<String> getGateways() {
        return checkout.getGateways();
    }

    /**
     * Takes the payment first, then saves the donation with it. If the payment is refused nothing is saved.
     * Returns the receipt of an online checkout, else null.
     */
    public GeneratedDocument add(Integer userId, String donorName, BigDecimal amount, DonationMethod method,
                                 List<AddOn> addOns, PaymentInput payment) {
        check(0, donorName, amount, method, addOns);
        Donation d = new Donation(0, userId, donorName.strip(), amount, method, addOns);
        ownedByCurrentDonor(d);
        return payAndSave(d, payment);
    }

    /**
     * STRATEGY: the stored donation switches to the chosen method at runtime, which takes the new method's payment.
     * Returns the receipt of an online checkout, else null.
     */
    public GeneratedDocument update(int id, Integer userId, String donorName, BigDecimal amount, DonationMethod method,
                                    List<AddOn> addOns, PaymentInput payment) {
        check(id, donorName, amount, method, addOns);
        Donation d = find(id);
        boolean newMethod = !d.getMethod().equals(method.getName());
        d.setUserId(userId);
        d.setDonorName(donorName.strip());
        d.setAmount(amount);
        d.setDonationMethod(method);
        d.setAddOns(addOns);
        ownedByCurrentDonor(d);
        if (newMethod) return payAndSave(d, payment);
        repo().update(d);
        return null;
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

    /** FACADE: an online donation goes through the checkout; any other is saved with its cheque, or with no payment. */
    private GeneratedDocument payAndSave(Donation d, PaymentInput input) {
        if (Payment.ONLINE.equals(d.getMethod())) return checkout.donate(d, decorate(d), input);
        Payment p = d.getDonationMethod().pay(decorate(d).cost(), input);
        DatabaseConnection.getInstance().getJdbi().useTransaction(h -> {
            DonationRepository donations = h.attach(DonationRepository.class);
            if (d.getId() == 0) d.setId(donations.add(d, LocalDate.now()));
            else donations.update(d);
            if (p == null) return;
            p.setDonationId(d.getId());
            h.attach(PaymentRepository.class).add(p);
        });
        return null;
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

    /**
     * Refuses a donation that cannot be saved, before any payment is taken; {@code id} is 0 for a new one.
     * Once a donation has a payment its amount, method and add-ons are fixed.
     */
    public void check(int id, String donorName, BigDecimal amount, DonationMethod method, List<AddOn> addOns) {
        if (donorName == null || donorName.isBlank()) throw new IllegalArgumentException("Donor is required");
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Amount can have at most 2 decimal places");
        if (amount.compareTo(MAX_AMOUNT) > 0) throw new IllegalArgumentException("Amount must be at most 99,999,999.99");
        if (method == null) throw new IllegalArgumentException("Method is required");
        if (id == 0) return;
        Donation d = find(id);
        boolean changed = !d.getMethod().equals(method.getName()) || d.getAmount().compareTo(amount) != 0
                || !d.getAddOns().equals(addOns);
        if (changed && hasPayment(id))
            throw new IllegalArgumentException("This donation already has a payment, so its amount, method and add-ons "
                    + "cannot change. Record a new donation instead.");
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
