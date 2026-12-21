package com.sanad.model.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * STATE PATTERN (Concrete State): registration is closed and attendance is being taken.
 */
public class ClosedState implements EventState {
    private final Event event;

    public ClosedState(Event event) {
        this.event = event;
    }

    @Override
    public void openRegistration() {
        throw new IllegalStateException("Registration for " + event.getName() + " is closed");
    }

    @Override
    public void register() {
        throw new IllegalStateException("Registration for " + event.getName() + " is closed");
    }

    @Override
    public void cancelRegistration() {
        throw new IllegalStateException("Registration for " + event.getName() + " is closed");
    }

    @Override
    public void closeRegistration() {
        throw new IllegalStateException("Registration for " + event.getName() + " is already closed");
    }

    @Override
    public void complete() {
        event.setState(event.getCompletedState());
    }

    @Override
    public void cancel() {
        event.setState(event.getCancelledState());
    }

    @Override
    public void markAttendance() {
        // attendance is allowed; the event stays closed
    }

    @Override
    public void editDetails(String name, LocalDate date, String location, String category, int capacity,
                            BigDecimal ticketPrice) {
        if (!event.hasTerms(capacity, ticketPrice))
            throw new IllegalStateException("Capacity and ticket price can only change while " + event.getName() + " is a draft");
        event.setDetails(name, date, location, category);
    }

    @Override
    public void announce() {
        // the announcement may go out
    }

    @Override
    public void discard() {
        event.cancel();
    }

    @Override
    public boolean isCancelled() {
        return false;
    }

    @Override
    public List<String> allowedActions() {
        return List.of(COMPLETE, CANCEL);
    }

    @Override
    public String toString() {
        return "CLOSED";
    }
}
