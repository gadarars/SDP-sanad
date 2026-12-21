-- Every admin command that was executed or undone. The username is copied so the entry survives deleting the user.
CREATE TABLE audit_log
(
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    action   VARCHAR(100) NOT NULL,
    record   VARCHAR(400) NOT NULL,
    done_at  DATETIME     NOT NULL
);
