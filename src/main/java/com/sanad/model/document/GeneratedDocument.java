package com.sanad.model.document;

import com.sanad.db.DatabaseConnection;
import com.sanad.model.admin.OrganizationSettings;
import com.sanad.model.admin.SettingsRepository;

/**
 * TEMPLATE METHOD PATTERN (Abstract Class): generate() runs the header, body, signature and footer steps in a fixed order.
 * Subclasses supply the title and body; needsSignature() is a hook that adds the signature step.
 */
public abstract class GeneratedDocument {
    private static final String DOUBLE_RULE = "═".repeat(60) + "\n";
    private static final String RULE = "─".repeat(60) + "\n";

    protected final OrganizationSettings organization;

    protected GeneratedDocument() {
        organization = DatabaseConnection.getInstance().getJdbi().onDemand(SettingsRepository.class).get();
    }

    public final String generate() {
        String text = header() + body();
        if (needsSignature()) {
            text += signature();
        }
        return text + footer();
    }

    public abstract String getTitle();

    protected abstract String body();

    protected boolean needsSignature() {
        return false;
    }

    protected final String header() {
        return DOUBLE_RULE + organization.getName() + "\n" + organization.getAddress() + "\n" + DOUBLE_RULE
                + getTitle().toUpperCase() + "\n\n";
    }

    protected final String signature() {
        return "\n\nSignature: ______________________\nFor " + organization.getName() + "\n";
    }

    protected final String footer() {
        return "\n" + RULE + "Tax registration number: " + organization.getTaxNumber() + "\n";
    }
}
