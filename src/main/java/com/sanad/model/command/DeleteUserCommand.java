package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.user.User;

/**
 * COMMAND PATTERN (Concrete Command): deletes a user; undo inserts the same row again.
 * The receiver is the AdminService.
 */
public class DeleteUserCommand implements Command {
    private final AdminService receiver;
    private final int id;
    private User deletedUser;
    private String passwordHash;

    public DeleteUserCommand(AdminService receiver, int id) {
        this.receiver = receiver;
        this.id = id;
    }

    @Override
    public void execute() {
        deletedUser = receiver.getUser(id);
        passwordHash = receiver.getPasswordHash(id);
        receiver.deleteUser(id);
        receiver.logAction(getAction(), getRecord());
    }

    @Override
    public void undo() {
        receiver.restoreUser(deletedUser, passwordHash);
        receiver.logAction("Undo: " + getAction(), getRecord());
    }

    private String getAction() {
        return "Delete user";
    }

    private String getRecord() {
        return deletedUser.getUsername() + " (#" + id + ")";
    }
}
