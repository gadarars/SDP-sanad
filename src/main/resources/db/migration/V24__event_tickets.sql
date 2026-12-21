-- An event may charge for its ticket; no price means it is free.
ALTER TABLE events
    ADD COLUMN ticket_price DECIMAL(10, 2) NULL CHECK (ticket_price > 0);

-- Every registration carries a ticket with a unique code. Existing registrations get a random one.
ALTER TABLE event_registrations
    ADD COLUMN ticket_code CHAR(12) NULL;
UPDATE event_registrations
SET ticket_code = UPPER(LEFT(SHA2(CONCAT(id, '-', UUID()), 256), 12));
ALTER TABLE event_registrations
    MODIFY ticket_code CHAR(12) NOT NULL,
    ADD CONSTRAINT uq_registration_ticket_code UNIQUE (ticket_code);
