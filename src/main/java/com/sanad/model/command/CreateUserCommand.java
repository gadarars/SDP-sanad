package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.user.User;

/**
 * COMMAND PATTERN (Concrete Command): adds a user; undo deletes it again.
 * The receiver is the AdminService.
 */
public class CreateUserCommand implements Command {
    private final AdminService receiver;
    private final User user;
    private final String passwordHash;
    private int newId;

    public CreateUserCommand(AdminService receiver, User user, String passwordHash) {
        this.receiver = receiver;
        this.user = user;
        this.passwordHash = passwordHash;
    }

    @Override
    public void execute() {
        newId = receiver.addUser(user, passwordHash);
        receiver.logAction(getAction(), getRecord());
    }

    @Override
    public void undo() {
        receiver.deleteUser(newId);
        receiver.logAction("Undo: " + getAction(), getRecord());
    }

    private String getAction() {
        return "Create user";
    }

    private String getRecord() {
        return user.getUsername() + " (#" + newId + ")";
    }
}
