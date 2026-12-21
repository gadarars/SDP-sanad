package com.sanad.model.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * STATE PATTERN (State): the actions whose behaviour depends on where the event is in its lifecycle.
 * An action the current state does not allow throws an IllegalStateException that says why.
 */
public interface EventState {
    String OPEN_REGISTRATION = "Open registration";
    String CLOSE_REGISTRATION = "Close registration";
    String COMPLETE = "Complete";
    String CANCEL = "Cancel";

    void openRegistration();

    void register();

    void cancelRegistration();

    void closeRegistration();

    void complete();

    void cancel();

    void markAttendance();

    /** Applies edited details; only a draft may change its capacity and ticket price. */
    void editDetails(String name, LocalDate date, String location, String category, int capacity, BigDecimal ticketPrice);

    /** Allows the event's announcement to be posted, or refuses it. */
    void announce();

    /** Readies the event for deletion: a running event is cancelled, a finished one is left as it is. */
    void discard();

    boolean isCancelled();

    /** The Events screen actions this state allows, so the screen can offer only those. */
    List<String> allowedActions();
}
