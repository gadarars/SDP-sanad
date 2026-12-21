-- Tasks are work that is not part of an event.
CREATE TABLE volunteer_tasks
(
    id              INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(255)  NOT NULL,
    date            DATE          NOT NULL,
    skill           VARCHAR(255)  NOT NULL,
    estimated_hours DECIMAL(5, 2) NOT NULL CHECK (estimated_hours > 0)
);

-- An assignment is to an event or to a task.
ALTER TABLE volunteer_assignments
    MODIFY event_id INT NULL,
    ADD COLUMN task_id INT NULL AFTER event_id,
    ADD CONSTRAINT uq_assignment_volunteer_task UNIQUE (volunteer_id, task_id),
    ADD CONSTRAINT fk_assignment_task FOREIGN KEY (task_id) REFERENCES volunteer_tasks (id) ON DELETE CASCADE;

-- Preferences are comma-separated EVENT_CATEGORY and VOLUNTEER_SKILL names.
ALTER TABLE volunteers
    ADD COLUMN preferred_categories VARCHAR(255) NULL AFTER available_days,
    ADD COLUMN preferred_task_types VARCHAR(255) NULL AFTER preferred_categories;
