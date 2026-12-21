package com.sanad.model.event;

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
    public List<String> allowedActions() {
        return List.of();
    }

    @Override
    public String toString() {
        return "COMPLETED";
    }
}
