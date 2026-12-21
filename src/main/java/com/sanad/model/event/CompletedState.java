package com.sanad.model.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * STATE PATTERN (Concrete State): the event took place; only attendance can still be marked.
 */
public class CompletedState implements EventState {
    private final Event event;

    public CompletedState(Event event) {
        this.event = event;
    }

    @Override
    public void openRegistration() {
        throw new IllegalStateException(event.getName() + " is already completed");
    }

    @Override
    public void register() {
        throw new IllegalStateException(event.getName() + " is already completed");
    }

    @Override
    public void cancelRegistration() {
        throw new IllegalStateException(event.getName() + " is already completed");
    }

    @Override
    public void closeRegistration() {
        throw new IllegalStateException(event.getName() + " is already completed");
    }

    @Override
    public void complete() {
        throw new IllegalStateException(event.getName() + " is already completed");
    }

    @Override
    public void cancel() {
        throw new IllegalStateException(event.getName() + " is already completed and cannot be cancelled");
    }

    @Override
    public void markAttendance() {
        // attendance is allowed; the event stays completed
    }

    @Override
    public void editDetails(String name, LocalDate date, String location, String category, int capacity,
                            BigDecimal ticketPrice) {
        throw new IllegalStateException(event.getName() + " is already completed and cannot be edited");
    }

    @Override
    public void announce() {
        throw new IllegalStateException(event.getName() + " is completed and cannot be announced");
    }

    @Override
    public void discard() {
        // a completed event is deleted as it is
    }

    @Override
    public boolean isCancelled() {
        return false;
    }

    @Override
    public List<String> allowedActions() {
        return List.of();
    }

    @Override
    public String toString() {
        return "COMPLETED";
    }
}
