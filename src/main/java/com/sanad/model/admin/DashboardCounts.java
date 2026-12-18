package com.sanad.model.admin;

/**
 * MODEL: the numbers on the admin dashboard, except the donation totals.
 */
public class DashboardCounts {
    private final int activeVolunteers;
    private final int upcomingEvents;
    private final int beneficiariesServed;

    public DashboardCounts(int activeVolunteers, int upcomingEvents, int beneficiariesServed) {
        this.activeVolunteers = activeVolunteers;
        this.upcomingEvents = upcomingEvents;
        this.beneficiariesServed = beneficiariesServed;
    }

    public int getActiveVolunteers() {
        return activeVolunteers;
    }

    public int getUpcomingEvents() {
        return upcomingEvents;
    }

    public int getBeneficiariesServed() {
        return beneficiariesServed;
    }
}
