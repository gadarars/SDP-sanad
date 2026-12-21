package com.sanad.model.event;

import java.time.LocalDate;
import java.util.UUID;

/**
 * MODEL: a user registered for an event, holding the ticket issued for it.
 */
public class Registration {
    private int id;
    private int eventId;
    private String eventName;
    private LocalDate eventDate;
    private int userId;
    private String username;
    private boolean attended;
    private String ticketCode;

    public Registration(int id, int eventId, String eventName, LocalDate eventDate, int userId, String username,
                        boolean attended, String ticketCode) {
        this.id = id;
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.userId = userId;
        this.username = username;
        this.attended = attended;
        this.ticketCode = ticketCode;
    }

    /** A random 12-character ticket code; the database keeps codes unique. */
    public static String newTicketCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public boolean isAttended() {
        return attended;
    }

    public String getTicketCode() {
        return ticketCode;
    }
}
