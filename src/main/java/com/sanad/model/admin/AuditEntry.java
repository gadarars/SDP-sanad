package com.sanad.model.admin;

import java.time.LocalDateTime;

/**
 * MODEL: one line of the audit log: who did what, to which record and when.
 */
public class AuditEntry {
    private final int id;
    private final String username;
    private final String action;
    private final String record;
    private final LocalDateTime doneAt;

    public AuditEntry(int id, String username, String action, String record, LocalDateTime doneAt) {
        this.id = id;
        this.username = username;
        this.action = action;
        this.record = record;
        this.doneAt = doneAt;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public String getRecord() {
        return record;
    }

    public LocalDateTime getDoneAt() {
        return doneAt;
    }
}
