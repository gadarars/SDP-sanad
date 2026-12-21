package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.user.User;

/**
 * COMMAND PATTERN (Concrete Command): changes a user; undo puts the old values back.
 * The receiver is the AdminService.
 */
public class EditUserCommand implements Command {
    private final AdminService receiver;
    private final User user;
    private final String passwordHash;
    private User oldUser;
    private String oldPasswordHash;

    public EditUserCommand(AdminService receiver, User user, String passwordHash) {
        this.receiver = receiver;
        this.user = user;
        this.passwordHash = passwordHash;
    }

    @Override
    public void execute() {
        oldUser = receiver.getUser(user.getId());
        // a null hash means the password is not being changed, so undo must not touch it either
        oldPasswordHash = passwordHash == null ? null : receiver.getPasswordHash(user.getId());
        receiver.updateUser(user, passwordHash);
        receiver.logAction(getAction(), getRecord());
    }

    @Override
    public void undo() {
        receiver.updateUser(oldUser, oldPasswordHash);
        receiver.logAction("Undo: " + getAction(), getRecord());
    }

    private String getAction() {
        return "Edit user";
    }

    private String getRecord() {
        return user.getUsername() + " (#" + user.getId() + ")";
    }
}
