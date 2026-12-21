package com.sanad.model.command;

/**
 * COMMAND PATTERN (NoCommand): a command that does nothing, so the invoker never holds null.
 */
public class NoCommand implements Command {

    @Override
    public void execute() { }

    @Override
    public void undo() { }
}
