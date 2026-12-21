package com.sanad.model.notification;

/**
 * MODEL: a group of people a bulk message can go to.
 * {@code name} is the volunteer skill or beneficiary need (a lookup name) or the event's name; {@code eventId} is
 * set only for an event's attendees.
 */
public record RecipientGroup(Kind kind, String name, int eventId) {

    public enum Kind { DONORS, VOLUNTEERS, BENEFICIARIES, ATTENDEES }
}
