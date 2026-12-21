-- Whether the attendee was already reminded of the event, so each registration is reminded at most once.
ALTER TABLE event_registrations
    ADD COLUMN reminded BOOLEAN NOT NULL DEFAULT FALSE;
