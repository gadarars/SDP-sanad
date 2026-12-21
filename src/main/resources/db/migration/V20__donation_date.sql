-- The day a donation was recorded, for the dashboard totals. Older donations stay NULL because their date is unknown.
ALTER TABLE donations
    ADD COLUMN donated_on DATE NULL;
