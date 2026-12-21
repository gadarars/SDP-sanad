package com.sanad.model.command;

import java.util.Stack;

/**
 * COMMAND PATTERN (Invoker).
 * Runs commands without knowing what they do and remembers them for undo.
 */
public class CommandInvoker {
    private Command command = new NoCommand();
    private final Stack<Command> history = new Stack<>();

    public void setCommand(Command command) {
        this.command = command;
    }

    public void buttonWasPressed() {
        command.execute();
        history.push(command);
    }

    /**
     * Undoes the last command. It stays in the history if the undo fails, so it can be tried again.
     */
    public void undoButtonWasPressed() {
        if (history.isEmpty()) throw new IllegalArgumentException("There is nothing to undo");
        Command last = history.peek();
        last.undo();
        history.pop();
    }
}
