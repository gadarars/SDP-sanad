package com.sanad.model.command;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.admin.AuditEntry;
import com.sanad.model.admin.AuditRepository;

import java.time.LocalDateTime;
import java.util.Stack;

/**
 * COMMAND PATTERN (Invoker).
 * Runs commands without knowing what they do, remembers them for undo, and logs each one.
 */
public class CommandInvoker {
    private Command command;
    private final Stack<Command> history = new Stack<>();

    public void setCommand(Command command) {
        this.command = command;
    }

    public void buttonWasPressed() {
        command.execute();
        history.push(command);
        log(command.getAction(), command);
    }

    /**
     * Undoes the last command. It stays in the history if the undo fails, so it can be tried again.
     */
    public void undoButtonWasPressed() {
        if (history.isEmpty()) throw new IllegalArgumentException("There is nothing to undo");
        Command last = history.peek();
        last.undo();
        history.pop();
        log("Undo: " + last.getAction(), last);
    }

    private static void log(String action, Command c) {
        String who = Session.getInstance().getCurrentUser().getUsername();
        DatabaseConnection.getInstance().getJdbi().onDemand(AuditRepository.class)
                .add(new AuditEntry(0, who, action, c.getRecord(), LocalDateTime.now()));
    }
}
