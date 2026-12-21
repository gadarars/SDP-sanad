-- Events move through a lifecycle (State pattern) and take a limited number of registrations.
ALTER TABLE events
    ADD COLUMN status   VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    ADD COLUMN capacity INT         NOT NULL DEFAULT 50;

-- Existing events already took registrations, so they start open with room for everyone registered.
UPDATE events e
SET e.capacity = GREATEST(50, (SELECT COUNT(*) FROM event_registrations r WHERE r.event_id = e.id)),
    e.status   = 'OPEN';

UPDATE events e
SET e.status = 'FULL'
WHERE (SELECT COUNT(*) FROM event_registrations r WHERE r.event_id = e.id) >= e.capacity;
