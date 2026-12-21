package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.user.User;

/**
 * COMMAND PATTERN (Concrete Command): deactivates or reactivates a user; undo restores the previous state.
 * The receiver is the AdminService.
 */
public class SetUserActiveCommand implements Command {
    private final AdminService receiver;
    private final User user;
    private final boolean active;
    private boolean prevActive;

    public SetUserActiveCommand(AdminService receiver, User user, boolean active) {
        this.receiver = receiver;
        this.user = user;
        this.active = active;
    }

    @Override
    public void execute() {
        prevActive = receiver.getUser(user.getId()).isActive();
        receiver.setUserActive(user.getId(), active);
        receiver.logAction(getAction(), getRecord());
    }

    @Override
    public void undo() {
        receiver.setUserActive(user.getId(), prevActive);
        receiver.logAction("Undo: " + getAction(), getRecord());
    }

    private String getAction() {
        return active ? "Reactivate user" : "Deactivate user";
    }

    private String getRecord() {
        return user.getUsername() + " (#" + user.getId() + ")";
    }
}
