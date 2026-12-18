package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.user.User;

/**
 * COMMAND PATTERN (Concrete Command): deactivates or reactivates a user; undo switches it back.
 * The receiver is the AdminService.
 */
public class SetUserActiveCommand implements Command {
    private final AdminService receiver;
    private final User user;
    private final boolean active;

    public SetUserActiveCommand(AdminService receiver, User user, boolean active) {
        this.receiver = receiver;
        this.user = user;
        this.active = active;
    }

    @Override
    public void execute() {
        receiver.setUserActive(user.getId(), active);
    }

    @Override
    public void undo() {
        receiver.setUserActive(user.getId(), !active);
    }

    @Override
    public String getAction() {
        return active ? "Reactivate user" : "Deactivate user";
    }

    @Override
    public String getRecord() {
        return user.getUsername() + " (#" + user.getId() + ")";
    }
}
