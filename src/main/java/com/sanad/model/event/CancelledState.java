package com.sanad.model.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * STATE PATTERN (Concrete State): the event was called off; nothing more can be done with it.
 */
public class CancelledState implements EventState {
    private final Event event;

    public CancelledState(Event event) {
        this.event = event;
    }

    @Override
    public void openRegistration() {
        refuse();
    }

    @Override
    public void register() {
        refuse();
    }

    @Override
    public void cancelRegistration() {
        refuse();
    }

    @Override
    public void closeRegistration() {
        refuse();
    }

    @Override
    public void complete() {
        refuse();
    }

    @Override
    public void cancel() {
        throw new IllegalStateException(event.getName() + " is already cancelled");
    }

    @Override
    public void markAttendance() {
        refuse();
    }

    @Override
    public void editDetails(String name, LocalDate date, String location, String category, int capacity,
                            BigDecimal ticketPrice) {
        throw new IllegalStateException(event.getName() + " is cancelled and cannot be edited");
    }

    @Override
    public void announce() {
        throw new IllegalStateException(event.getName() + " is cancelled and cannot be announced");
    }

    @Override
    public void discard() {
        // a cancelled event is deleted as it is
    }

    @Override
    public boolean isCancelled() {
        return true;
    }

    private void refuse() {
        throw new IllegalStateException(event.getName() + " is cancelled");
    }

    @Override
    public List<String> allowedActions() {
        return List.of();
    }

    @Override
    public String toString() {
        return "CANCELLED";
    }
}
