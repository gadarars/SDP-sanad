package com.sanad.model.command;

/**
 * COMMAND PATTERN (Command).
 * One admin action wrapped in an object, so it can be run, undone and logged.
 */
public interface Command {
    void execute();

    void undo();
}
