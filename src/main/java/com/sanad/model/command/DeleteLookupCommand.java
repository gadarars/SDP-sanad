package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.lookup.Lookup;

/**
 * COMMAND PATTERN (Concrete Command): deletes a lookup value; undo inserts the same row again.
 * The receiver is the AdminService.
 */
public class DeleteLookupCommand implements Command {
    private final AdminService receiver;
    private final int id;
    private Lookup deletedLookup;

    public DeleteLookupCommand(AdminService receiver, int id) {
        this.receiver = receiver;
        this.id = id;
    }

    @Override
    public void execute() {
        deletedLookup = receiver.getLookup(id);
        receiver.deleteLookup(id);
        receiver.logAction(getAction(), getRecord());
    }

    @Override
    public void undo() {
        receiver.restoreLookup(deletedLookup);
        receiver.logAction("Undo: " + getAction(), getRecord());
    }

    private String getAction() {
        return "Delete lookup value";
    }

    private String getRecord() {
        return deletedLookup.getKind() + " / " + deletedLookup.getName() + " (#" + id + ")";
    }
}
