package com.sanad.model.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * STATE PATTERN (Concrete State): registration is open and places are left.
 */
public class OpenState implements EventState {
    private final Event event;

    public OpenState(Event event) {
        this.event = event;
    }

    @Override
    public void openRegistration() {
        throw new IllegalStateException("Registration for " + event.getName() + " is already open");
    }

    @Override
    public void register() {
        event.addRegistration();
        if (event.getRegistered() >= event.getCapacity()) event.setState(event.getFullState());
    }

    @Override
    public void cancelRegistration() {
        event.removeRegistration();
    }

    @Override
    public void closeRegistration() {
        event.setState(event.getClosedState());
    }

    @Override
    public void complete() {
        throw new IllegalStateException("Close registration for " + event.getName() + " before completing it");
    }

    @Override
    public void cancel() {
        event.setState(event.getCancelledState());
    }

    @Override
    public void markAttendance() {
        throw new IllegalStateException("Attendance can be marked only after registration for " + event.getName() + " closes");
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
        return List.of(CLOSE_REGISTRATION, CANCEL);
    }

    @Override
    public String toString() {
        return "OPEN";
    }
}
