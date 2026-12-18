package com.sanad.model.command;

import com.sanad.model.admin.AdminService;
import com.sanad.model.lookup.Lookup;

/**
 * COMMAND PATTERN (Concrete Command): adds a lookup value; undo deletes it again.
 * The receiver is the AdminService.
 */
public class CreateLookupCommand implements Command {
    private final AdminService receiver;
    private final Lookup lookup;
    private int newId;

    public CreateLookupCommand(AdminService receiver, Lookup lookup) {
        this.receiver = receiver;
        this.lookup = lookup;
    }

    @Override
    public void execute() {
        newId = receiver.addLookup(lookup);
    }

    @Override
    public void undo() {
        receiver.deleteLookup(newId);
    }

    @Override
    public String getAction() {
        return "Create lookup value";
    }

    @Override
    public String getRecord() {
        return lookup.getKind() + " / " + lookup.getName() + " (#" + newId + ")";
    }
}
