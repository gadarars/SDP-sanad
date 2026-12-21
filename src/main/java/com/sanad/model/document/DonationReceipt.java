package com.sanad.model.document;

import com.sanad.model.donation.Donation;
import com.sanad.model.donation.DonationComponent;

/**
 * TEMPLATE METHOD PATTERN (Concrete Class): the receipt for one donation and its add-ons.
 */
public class DonationReceipt extends GeneratedDocument {
    private final Donation donation;
    private final DonationComponent total;

    /**
     * {@code total} is the donation wrapped in its add-ons.
     */
    public DonationReceipt(Donation donation, DonationComponent total) {
        this.donation = donation;
        this.total = total;
    }

    @Override
    public String getTitle() {
        return "Donation receipt #" + donation.getId();
    }

    @Override
    protected String body() {
        return String.format("%-18s: #%d%n", "Receipt No", donation.getId())
                + String.format("%-18s: %s%n", "Donor Name", donation.getDonorName())
                + String.format("%-18s: %s%n", "Method", donation.getDonationMethod().getLabel())
                + String.format("%-18s: EGP %,.2f%n", "Base Amount", donation.getAmount())
                + String.format("%-18s: %s%n", "Details", total.getDescription())
                + String.format("%-18s: EGP %,.2f%n%n", "Total Amount", total.cost())
                + "Status: " + donation.performProcess() + "\n\n"
                + "Thank you for your generosity!\n";
    }
}
