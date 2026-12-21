package com.sanad.model.document;

import com.sanad.model.event.Event;
import com.sanad.model.event.Registration;
import com.sanad.model.payment.Payment;

/**
 * TEMPLATE METHOD PATTERN (Concrete Class): the ticket issued for one registration, with the price paid for it.
 */
public class EventTicket extends GeneratedDocument {
    private final Event event;
    private final Registration registration;
    private final Payment payment;

    /** {@code payment} is the ticket's latest payment, or null for a free ticket. */
    public EventTicket(Event event, Registration registration, Payment payment) {
        this.event = event;
        this.registration = registration;
        this.payment = payment;
    }

    @Override
    public String getTitle() {
        return "Event ticket " + registration.getTicketCode();
    }

    @Override
    protected String body() {
        String location = event.getLocation() == null || event.getLocation().isBlank() ? "To be announced" : event.getLocation();
        return String.format("%-18s: %s%n", "Ticket Code", registration.getTicketCode())
                + String.format("%-18s: %s%n", "Event", event.getName())
                + String.format("%-18s: %s%n", "Date", event.getDate() == null ? "To be announced" : event.getDate())
                + String.format("%-18s: %s%n", "Location", location)
                + String.format("%-18s: %s%n", "Attendee", registration.getUsername())
                + String.format("%-18s: %s%n%n", "Price Paid",
                payment == null ? "Free" : String.format("EGP %,.2f", payment.getAmount()))
                + (payment == null ? "" : "Status: " + payment.describe() + "\n\n")
                + "Show this code at the entrance.\n";
    }
}
