package com.sanad.model.event;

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
    public List<String> allowedActions() {
        return List.of(CLOSE_REGISTRATION, CANCEL);
    }

    @Override
    public String toString() {
        return "OPEN";
    }
}
