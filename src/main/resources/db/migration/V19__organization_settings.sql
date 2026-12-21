-- The organization's own details, always exactly one row.
CREATE TABLE organization_settings
(
    id         INT PRIMARY KEY CHECK (id = 1),
    name       VARCHAR(255) NOT NULL,
    address    VARCHAR(255) NOT NULL,
    tax_number VARCHAR(50)  NOT NULL
);

INSERT INTO organization_settings(id, name, address, tax_number)
VALUES (1, 'Sanad', '', '');
