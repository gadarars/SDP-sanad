-- Every payment taken for a donation or an event registration. Only a card's last 4 digits are kept:
-- never the full card number, CVV or wallet PIN.
-- A payment belongs to either a donation or a registration, and neither can be deleted while it has one.
CREATE TABLE payments
(
    id                INT AUTO_INCREMENT PRIMARY KEY,
    donation_id       INT            NULL,
    registration_id   INT            NULL,
    amount            DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    method            VARCHAR(20)    NOT NULL,
    status            VARCHAR(20)    NOT NULL CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'REFUNDED')),
    gateway           VARCHAR(50)    NULL,
    gateway_reference VARCHAR(100)   NULL,
    refund_reference  VARCHAR(100)   NULL,
    card_last4        CHAR(4)        NULL,
    cheque_number     VARCHAR(20)    NULL,
    bank              VARCHAR(100)   NULL,
    created_at        DATETIME       NOT NULL,
    updated_at        DATETIME       NOT NULL,
    CONSTRAINT chk_payments_pays_for CHECK ((donation_id IS NULL) <> (registration_id IS NULL)),
    FOREIGN KEY (donation_id) REFERENCES donations (id),
    FOREIGN KEY (registration_id) REFERENCES event_registrations (id)
);
