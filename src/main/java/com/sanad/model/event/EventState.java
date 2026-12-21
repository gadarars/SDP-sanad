package com.sanad.model.event;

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

    /** The Events screen actions this state allows, so the screen can offer only those. */
    List<String> allowedActions();
}
