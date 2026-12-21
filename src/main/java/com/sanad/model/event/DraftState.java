package com.sanad.model.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * STATE PATTERN (Concrete State): the event is being planned and nobody can register yet.
 */
public class DraftState implements EventState {
    private final Event event;

    public DraftState(Event event) {
        this.event = event;
    }

    @Override
    public void openRegistration() {
        event.setState(event.getOpenState());
    }

    @Override
    public void register() {
        throw new IllegalStateException(event.getName() + " is not open for registration yet");
    }

    @Override
    public void cancelRegistration() {
        throw new IllegalStateException(event.getName() + " has no registrations yet");
    }

    @Override
    public void closeRegistration() {
        throw new IllegalStateException("Registration for " + event.getName() + " has not been opened");
    }

    @Override
    public void complete() {
        throw new IllegalStateException(event.getName() + " is still a draft");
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
        event.setDetails(name, date, location, category);
        event.setTerms(capacity, ticketPrice);
    }

    @Override
    public void announce() {
        // the announcement may go out before registration opens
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
        return List.of(OPEN_REGISTRATION, CANCEL);
    }

    @Override
    public String toString() {
        return "DRAFT";
    }
}
