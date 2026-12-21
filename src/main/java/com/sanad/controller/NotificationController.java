package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.event.Event;
import com.sanad.model.event.EventRepository;
import com.sanad.model.event.Registration;
import com.sanad.model.event.RegistrationRepository;
import com.sanad.model.notification.EmailSender;
import com.sanad.model.notification.Notification;
import com.sanad.model.notification.NotificationRepository;
import com.sanad.model.notification.NotificationSender;
import com.sanad.model.notification.Notifier;
import com.sanad.model.notification.RecipientGroup;
import com.sanad.model.notification.RecipientGroup.Kind;
import com.sanad.model.notification.SmsSender;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;
import com.sanad.model.user.UserType;

import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER: the notifications that were sent, bulk messages to a recipient group, and event reminders.
 * STRATEGY PATTERN (Client): picks the concrete NotificationSender for each recipient and hands it to a Notifier.
 */
public class NotificationController {

    /** Size of the notifications.message column. */
    private static final int MAX_MESSAGE = 500;
    private static final int MAX_REMINDER_DAYS = 365;

    private final LookupController lookups = new LookupController();

    public List<Notification> getAll() { return repo().findAll(); }

    /** Every group a message can go to: all donors, volunteers by skill, beneficiaries by need, attendees by event. */
    public List<RecipientGroup> getGroups() {
        List<RecipientGroup> groups = new ArrayList<>();
        groups.add(new RecipientGroup(Kind.DONORS, null, 0));
        for (String skill : lookups.getNames("VOLUNTEER_SKILL")) groups.add(new RecipientGroup(Kind.VOLUNTEERS, skill, 0));
        for (String need : lookups.getNames("NEED_TYPE")) groups.add(new RecipientGroup(Kind.BENEFICIARIES, need, 0));
        for (Event e : events().findAll()) groups.add(new RecipientGroup(Kind.ATTENDEES, e.getName(), e.getId()));
        return groups;
    }

    public List<User> getMembers(RecipientGroup group) {
        Session.getInstance().requireManager();
        return switch (group.kind()) {
            case DONORS -> users().findByRole(UserType.DONOR.name());
            case VOLUNTEERS -> users().findVolunteersWithSkill(group.name());
            case BENEFICIARIES -> users().findBeneficiariesWithNeed(group.name());
            case ATTENDEES -> registrations().findAttendees(group.eventId());
        };
    }

    /** Sends {@code message} to everyone in the group and says how many got it and how many were skipped. */
    public String send(RecipientGroup group, String message) {
        if (group == null) throw new IllegalArgumentException("Pick a recipient group");
        if (message == null || message.isBlank()) throw new IllegalArgumentException("Write a message");
        String text = message.strip();
        if (text.length() > MAX_MESSAGE) throw new IllegalArgumentException("Message must be at most " + MAX_MESSAGE + " characters");
        Notifier notifier = new Notifier(new EmailSender());
        int sent = 0, skipped = 0;
        for (User u : getMembers(group)) {
            if (deliver(notifier, u, text)) sent++;
            else skipped++;
        }
        return summary("Message sent to", sent, skipped);
    }

    /** Reminds every attendee of events in the next {@code days} days, once per event and attendee. */
    public String sendReminders(int days) {
        Session.getInstance().requireManager();
        if (days < 0 || days > MAX_REMINDER_DAYS)
            throw new IllegalArgumentException("Days must be between 0 and " + MAX_REMINDER_DAYS);
        Notifier notifier = new Notifier(new EmailSender());
        int sent = 0, skipped = 0;
        for (Registration r : registrations().findDueReminders(days)) {
            User u = users().findById(r.getUserId()).orElseThrow();
            // a skipped attendee stays un-reminded, so adding contact details later still gets them the reminder
            if (deliver(notifier, u, "Reminder: " + r.getEventName() + " is on " + r.getEventDate())) {
                registrations().markReminded(r.getId());
                sent++;
            } else skipped++;
        }
        return summary("Reminder sent to", sent, skipped);
    }

    /** STRATEGY: email when the user has an address, else SMS when they have a phone, else nothing. */
    static NotificationSender senderFor(User u) {
        return has(u.getEmail()) ? new EmailSender() : has(u.getPhone()) ? new SmsSender() : null;
    }

    /** Swaps the notifier to the recipient's channel and sends; false when the user has no email or phone. */
    private static boolean deliver(Notifier notifier, User u, String message) {
        NotificationSender sender = senderFor(u);
        if (sender == null) return false;
        notifier.setSender(sender);
        notifier.send(u, message);
        return true;
    }

    private static String summary(String what, int sent, int skipped) {
        return what + " " + sent + (sent == 1 ? " person" : " people")
                + (skipped == 0 ? "" : "; " + skipped + " skipped with no email or phone");
    }

    private static boolean has(String value) {
        return value != null && !value.isBlank();
    }

    private static NotificationRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(NotificationRepository.class);
    }

    private static UserRepository users() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(UserRepository.class);
    }

    private static RegistrationRepository registrations() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(RegistrationRepository.class);
    }

    private static EventRepository events() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(EventRepository.class);
    }
}
