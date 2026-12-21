-- Programs, each addressing one NEED_TYPE; a distribution can belong to one.
CREATE TABLE programs
(
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    need VARCHAR(255) NOT NULL,
    CONSTRAINT uq_programs_name UNIQUE (name)
);

ALTER TABLE distributions
    ADD COLUMN program_id INT NULL,
    ADD CONSTRAINT fk_distributions_program FOREIGN KEY (program_id) REFERENCES programs (id) ON DELETE SET NULL;

-- Staff assessments of a beneficiary in a program, scored from 1 to 5.
CREATE TABLE assessments
(
    id             INT AUTO_INCREMENT PRIMARY KEY,
    beneficiary_id INT          NOT NULL,
    program_id     INT          NOT NULL,
    assessed_on    DATE         NOT NULL,
    score          TINYINT      NOT NULL,
    notes          VARCHAR(255) NULL,
    CONSTRAINT chk_assessments_score CHECK (score BETWEEN 1 AND 5),
    CONSTRAINT fk_assessments_beneficiary FOREIGN KEY (beneficiary_id) REFERENCES beneficiaries (id) ON DELETE CASCADE,
    CONSTRAINT fk_assessments_program FOREIGN KEY (program_id) REFERENCES programs (id) ON DELETE CASCADE
);
