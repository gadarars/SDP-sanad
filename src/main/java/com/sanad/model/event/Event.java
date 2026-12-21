package com.sanad.model.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * MODEL: an event (fundraiser, workshop, outreach...).
 * OBSERVER PATTERN (Concrete Subject): its registered attendees and assigned volunteers are its observers.
 * STATE PATTERN (Context): holds its current lifecycle state and delegates each action to it.
 */
public class Event implements Subject {
    private int id;
    private String name;
    private LocalDate date;
    private String location;
    private String category;
    private int capacity;
    private BigDecimal ticketPrice;
    private int registered;
    private final List<Observer> observers = new ArrayList<>();
    private boolean changed;

    private final EventState draftState;
    private final EventState openState;
    private final EventState fullState;
    private final EventState closedState;
    private final EventState completedState;
    private final EventState cancelledState;
    private EventState state;

    /**
     * {@code status} is the stored state name, e.g. OPEN; a new event (null) starts as a draft.
     * {@code ticketPrice} is null for a free event.
     */
    public Event(int id, String name, LocalDate date, String location, String category, String status,
                 int capacity, BigDecimal ticketPrice, int registered) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.category = category;
        this.capacity = capacity;
        this.ticketPrice = ticketPrice;
        this.registered = registered;

        draftState = new DraftState(this);
        openState = new OpenState(this);
        fullState = new FullState(this);
        closedState = new ClosedState(this);
        completedState = new CompletedState(this);
        cancelledState = new CancelledState(this);
        state = draftState;
        for (EventState s : List.of(openState, fullState, closedState, completedState, cancelledState))
            if (s.toString().equals(status)) state = s;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getCategory() {
        return category;
    }

    public int getCapacity() {
        return capacity;
    }

    /** Null when the event is free. */
    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public int getRegistered() {
        return registered;
    }

    /**
     * The stored name of the current state, e.g. OPEN.
     */
    public String getStatus() {
        return state.toString();
    }

    public List<String> getAllowedActions() {
        return state.allowedActions();
    }

    // Each action is delegated to the current state, which may move the event to its next state.

    public void openRegistration() {
        state.openRegistration();
    }

    public void register() {
        state.register();
    }

    public void cancelRegistration() {
        state.cancelRegistration();
    }

    public void closeRegistration() {
        state.closeRegistration();
    }

    public void complete() {
        state.complete();
    }

    /**
     * Moves the event to Cancelled; the caller saves it, then calls {@link #statusChanged()}.
     */
    public void cancel() {
        state.cancel();
        setChanged();
    }

    public void markAttendance() {
        state.markAttendance();
    }

    /**
     * Applies the edited details; the caller saves them, then calls {@link #detailsChanged()}.
     */
    public void editDetails(String name, LocalDate date, String location, String category, int capacity,
                            BigDecimal ticketPrice) {
        state.editDetails(name, date, location, category, capacity, ticketPrice);
    }

    public void announce() {
        state.announce();
    }

    /**
     * Cancels a running event that is about to be deleted; the caller then calls {@link #statusChanged()}.
     */
    public void discard() {
        state.discard();
    }

    void setState(EventState state) {
        this.state = state;
    }

    void addRegistration() {
        registered++;
    }

    void removeRegistration() {
        registered--;
    }

    public EventState getDraftState() {
        return draftState;
    }

    public EventState getOpenState() {
        return openState;
    }

    public EventState getFullState() {
        return fullState;
    }

    public EventState getClosedState() {
        return closedState;
    }

    public EventState getCompletedState() {
        return completedState;
    }

    public EventState getCancelledState() {
        return cancelledState;
    }

    @Override
    public void registerObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    /**
     * Tells the observers only if the event was cancelled or its name, date or location changed since they were last told.
     */
    @Override
    public void notifyObservers() {
        if (!changed) return;
        for (Observer o : observers) o.update(name, date, location, state.isCancelled());
        changed = false;
    }

    private void setChanged() {
        changed = true;
    }

    public void detailsChanged() {
        notifyObservers();
    }

    public void statusChanged() {
        notifyObservers();
    }

    void setDetails(String name, LocalDate date, String location, String category) {
        if (!Objects.equals(this.name, name) || !Objects.equals(this.date, date)
                || !Objects.equals(this.location, location)) setChanged();
        this.name = name;
        this.date = date;
        this.location = location;
        this.category = category;
    }

    void setTerms(int capacity, BigDecimal ticketPrice) {
        this.capacity = capacity;
        this.ticketPrice = ticketPrice;
    }

    /** True when the capacity and ticket price are unchanged; prices compare by value, so 50 equals 50.00. */
    boolean hasTerms(int capacity, BigDecimal ticketPrice) {
        return capacity == this.capacity && (ticketPrice == null ? this.ticketPrice == null
                : this.ticketPrice != null && ticketPrice.compareTo(this.ticketPrice) == 0);
    }
}
