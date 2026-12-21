package com.sanad.model.command;

/**
 * COMMAND PATTERN (Command).
 * One admin action wrapped in an object, so it can be run, undone and logged.
 */
public interface Command {
    void execute();

    void undo();

    /**
     * What this command does, for the audit log, e.g. "Delete user".
     */
    String getAction();

    /**
     * Which record it changed, for the audit log, e.g. "sara (#5)".
     */
    String getRecord();
}
