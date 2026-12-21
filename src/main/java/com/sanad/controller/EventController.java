package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.event.AssignedVolunteer;
import com.sanad.model.event.Attendee;
import com.sanad.model.event.Event;
import com.sanad.model.event.EventRepository;
import com.sanad.model.event.RegistrationRepository;
import com.sanad.model.notification.NotificationSender;
import com.sanad.model.notification.NotificationSenders;
import com.sanad.model.payment.PaymentRepository;
import com.sanad.model.user.User;
import com.sanad.model.volunteer.AssignmentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** CONTROLLER: validates input from the view and calls the repository. */
public class EventController {

    private static final String CATEGORY_KIND = "EVENT_CATEGORY";

    /** Largest price the DECIMAL(10,2) column holds. */
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final LookupController lookups = new LookupController();

    public List<Event> getAll() { return repo().findAll(); }

    public List<String> getCategories() { return lookups.getNames(CATEGORY_KIND); }

    public boolean canEdit() { return Session.getInstance().managesAllRecords(); }

    public void add(String name, LocalDate date, String location, String category, int capacity, BigDecimal ticketPrice) {
        check(name, category, capacity, ticketPrice);
        repo().add(new Event(0, name.strip(), date, location, category, null, capacity, ticketPrice, 0));
    }

    /** STATE: the event's state accepts or refuses the edit; OBSERVER: once saved, its attendees and assigned volunteers are told. */
    public void update(int id, String name, LocalDate date, String location, String category, int capacity,
                       BigDecimal ticketPrice) {
        check(name, category, capacity, ticketPrice);
        Event e = find(id);
        e.editDetails(name.strip(), date, location, category, capacity, ticketPrice);
        repo().update(e);
        attachObservers(e);
        e.detailsChanged();
    }

    /** STATE: each lifecycle action asks the event's current state, then stores where it moved. */
    public void openRegistration(Event event) {
        act(event, Event::openRegistration);
    }

    public void closeRegistration(Event event) {
        act(event, Event::closeRegistration);
    }

    public void complete(Event event) {
        act(event, Event::complete);
    }

    /** Cancels the event, then tells its attendees and assigned volunteers. */
    public void cancel(Event event) {
        Event e = act(event, Event::cancel);
        attachObservers(e);
        e.statusChanged();
    }

    /**
     * Deletes the event; one that was still running is cancelled first, so its people hear about it.
     * An event with a paid ticket is kept together with its payments.
     */
    public void delete(int id) {
        Session.getInstance().requireManager();
        Event e = find(id);
        if (DatabaseConnection.getInstance().getJdbi().onDemand(PaymentRepository.class).existsForEvent(id))
            throw new IllegalArgumentException(e.getName() + " has ticket payments on record, so it cannot be deleted. Cancel it instead.");
        e.discard();
        attachObservers(e);
        e.statusChanged();
        repo().delete(id);
    }

    private static Event act(Event event, Consumer<Event> action) {
        Session.getInstance().requireManager();
        Event e = find(event.getId());
        action.accept(e);
        repo().updateStatus(e);
        return e;
    }

    private void check(String name, String category, int capacity, BigDecimal ticketPrice) {
        Session.getInstance().requireManager();
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Event name is required");
        if (category != null && !getCategories().contains(category))
            throw new IllegalArgumentException("'" + category + "' is not in the " + CATEGORY_KIND + " lookup list");
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be at least 1");
        if (ticketPrice == null) return;
        if (ticketPrice.signum() <= 0) throw new IllegalArgumentException("Ticket price must be positive; leave it empty for a free event");
        if (ticketPrice.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Ticket price can have at most 2 decimal places");
        if (ticketPrice.compareTo(MAX_PRICE) > 0) throw new IllegalArgumentException("Ticket price must be at most 99,999,999.99");
    }

    private static Event find(int id) {
        return repo().findById(id).orElseThrow(() -> new IllegalArgumentException("Event not found"));
    }

    private static void attachObservers(Event e) {
        Set<Integer> notified = new HashSet<>();
        for (User u : registrations().findAttendees(e.getId())) {
            NotificationSender sender = NotificationSenders.forUser(u);
            if (sender != null && notified.add(u.getId())) new Attendee(e, u, sender);
        }
        for (User u : assignments().findAssignedUsers(e.getId())) {
            NotificationSender sender = NotificationSenders.forUser(u);
            if (sender != null && notified.add(u.getId())) new AssignedVolunteer(e, u, sender);
        }
    }

    private static EventRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(EventRepository.class);
    }

    private static RegistrationRepository registrations() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(RegistrationRepository.class);
    }

    private static AssignmentRepository assignments() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(AssignmentRepository.class);
    }
}
