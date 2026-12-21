package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.lookup.Lookup;

/**
 * COMMAND PATTERN (Concrete Command): changes a lookup value; undo puts the old one back.
 * The receiver is the AdminService.
 */
public class EditLookupCommand implements Command {
    private final AdminService receiver;
    private final Lookup lookup;
    private Lookup oldLookup;

    public EditLookupCommand(AdminService receiver, Lookup lookup) {
        this.receiver = receiver;
        this.lookup = lookup;
    }

    @Override
    public void execute() {
        oldLookup = receiver.getLookup(lookup.getId());
        receiver.updateLookup(lookup);
        receiver.logAction(getAction(), getRecord());
    }

    @Override
    public void undo() {
        receiver.updateLookup(oldLookup);
        receiver.logAction("Undo: " + getAction(), getRecord());
    }

    private String getAction() {
        return "Edit lookup value";
    }

    private String getRecord() {
        return lookup.getKind() + " / " + lookup.getName() + " (#" + lookup.getId() + ")";
    }
}
