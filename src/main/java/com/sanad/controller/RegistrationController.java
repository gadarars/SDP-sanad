package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.checkout.CheckoutFacade;
import com.sanad.model.document.EventTicket;
import com.sanad.model.event.Event;
import com.sanad.model.event.EventRepository;
import com.sanad.model.event.Registration;
import com.sanad.model.event.RegistrationRepository;
import com.sanad.model.payment.Payment;
import com.sanad.model.payment.PaymentInput;
import com.sanad.model.payment.PaymentRepository;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;

import java.sql.SQLException;
import java.util.List;

/**
 * CONTROLLER: validates input from the view and calls the repository.
 * STATE: the event's current state decides whether a registration or attendance is allowed.
 * FACADE PATTERN (Client): a ticket for a priced event is paid and saved only through CheckoutFacade.
 */
public class RegistrationController {

    private static final int DUPLICATE_KEY = 1062;

    private final CheckoutFacade checkout = new CheckoutFacade();

    /** Staff see every registration; anyone else sees only their own. */
    public List<Registration> getAll() {
        return repo().findAll().stream().filter(r -> Session.getInstance().canSee(r.getUserId())).toList();
    }

    /** Users who can be registered; anyone but staff can only register themselves. */
    public List<User> getUsers() {
        User me = Session.getInstance().getCurrentUser();
        return me.managesAllRecords() ? userRepo().findAll() : List.of(me);
    }

    public boolean canMarkAttended() { return Session.getInstance().managesAllRecords(); }

    /** Names of the gateways a ticket can be paid through. */
    public List<String> getGateways() {
        return checkout.getGateways();
    }

    /** Staff see everyone registered for the event; anyone else sees only themselves. */
    public List<String> registeredNames(Event event) {
        if (event == null) return List.of();
        return repo().findByEvent(event.getId()).stream().filter(r -> Session.getInstance().canSee(r.getUserId()))
                .map(Registration::getUsername).toList();
    }

    /**
     * Refuses a registration that cannot be made, before any payment is taken; returns the event as stored.
     * STATE: only an event whose state accepts registrations can be registered for.
     */
    public Event check(User user, Event event) {
        validated(0, user, event);
        Event e = event(event.getId());
        e.register();
        if (repo().findByEvent(e.getId()).stream().anyMatch(r -> r.getUserId() == user.getId()))
            throw new IllegalArgumentException(user.getUsername() + " is already registered for " + e.getName());
        return e;
    }

    /**
     * Registers the user and returns their ticket. A priced event is paid for first through the checkout,
     * and the registration is kept only if the payment succeeds; {@code payment} is ignored for a free event.
     */
    public EventTicket add(User user, Event event, PaymentInput payment) {
        Event e = check(user, event);
        Registration r = validated(0, user, e);
        EventTicket ticket;
        if (e.getTicketPrice() == null) {
            unique(user, e, () -> r.setId(repo().add(r)));
            ticket = new EventTicket(e, r, null);
        } else {
            ticket = checkout.buyTicket(e, r, payment);
        }
        eventRepo().updateStatus(e);
        return ticket;
    }

    /**
     * Moving a registration to another event gives up the old place and takes one in the new event.
     * A paid ticket stays with its event and user, and a registration cannot move into a priced event without paying.
     */
    public void update(int id, User user, Event event) {
        Registration old = find(id);
        Registration r = validated(id, user, event);
        boolean moved = old.getEventId() != event.getId();
        if (isPaid(id) && (moved || old.getUserId() != user.getId()))
            throw new IllegalArgumentException("A paid ticket cannot move to another event or user");
        if (!moved) {
            unique(user, event, () -> repo().update(r));
            return;
        }
        Event from = event(old.getEventId()), to = event(event.getId());
        if (to.getTicketPrice() != null)
            throw new IllegalArgumentException(to.getName() + " has a ticket price; register for it to pay for the ticket");
        from.cancelRegistration();
        to.register();
        unique(user, event, () -> repo().update(r));
        eventRepo().updateStatus(from);
        eventRepo().updateStatus(to);
    }

    /** Cancels the registration; a paid one is kept together with its payment. */
    public void delete(int id) {
        Event e = event(find(id).getEventId());
        if (isPaid(id))
            throw new IllegalArgumentException("This registration has a ticket payment on record, so it cannot be deleted.");
        e.cancelRegistration();
        repo().delete(id);
        eventRepo().updateStatus(e);
    }

    public void markAttended(Registration r) {
        Session.getInstance().requireManager();
        event(r.getEventId()).markAttendance();
        repo().markAttended(r.getId());
    }

    /** Marks the holder of the ticket {@code code} as attended and returns their registration. */
    public Registration markAttendedByCode(String code) {
        Session.getInstance().requireManager();
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Ticket code is required");
        Registration r = repo().findByTicketCode(code.strip().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("No ticket has the code " + code.strip()));
        markAttended(r);
        return r;
    }

    /** TEMPLATE METHOD: the ticket of a registration, with its latest payment. */
    public EventTicket ticket(Registration registration) {
        Registration r = find(registration.getId());
        Payment latest = paymentRepo().findByRegistration(r.getId()).stream().findFirst().orElse(null);
        return new EventTicket(event(r.getEventId()), r, latest);
    }

    private static boolean isPaid(int registrationId) {
        return !paymentRepo().findByRegistration(registrationId).isEmpty();
    }

    private Registration find(int id) {
        return getAll().stream().filter(r -> r.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("You can only change your own registrations"));
    }

    private static Event event(int id) {
        return eventRepo().findById(id).orElseThrow(() -> new IllegalArgumentException("Event not found"));
    }

    /** A new registration ({@code id} 0) gets a new ticket code; a stored one keeps its own. */
    private static Registration validated(int id, User user, Event event) {
        if (user == null) throw new IllegalArgumentException("User is required");
        if (event == null) throw new IllegalArgumentException("Event is required");
        Session.getInstance().requireOwner(user.getId());
        return new Registration(id, event.getId(), event.getName(), event.getDate(), user.getId(), user.getUsername(),
                false, id == 0 ? Registration.newTicketCode() : null);
    }

    private static void unique(User user, Event event, Runnable write) {
        try {
            write.run();
        } catch (UnableToExecuteStatementException e) {
            if (!(e.getCause() instanceof SQLException s && s.getErrorCode() == DUPLICATE_KEY)) throw e;
            throw new IllegalArgumentException(user.getUsername() + " is already registered for " + event.getName());
        }
    }

    private static RegistrationRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(RegistrationRepository.class);
    }

    private static EventRepository eventRepo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(EventRepository.class);
    }

    private static PaymentRepository paymentRepo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(PaymentRepository.class);
    }

    private static UserRepository userRepo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(UserRepository.class);
    }
}
