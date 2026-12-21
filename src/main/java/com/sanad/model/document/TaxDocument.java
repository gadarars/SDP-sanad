package com.sanad.model.document;

import com.sanad.model.donation.Donation;

import java.math.BigDecimal;
import java.util.List;

/**
 * TEMPLATE METHOD PATTERN (Concrete Class): one donor's donations in a tax year, with the total.
 */
public class TaxDocument extends GeneratedDocument {
    private final String donorName;
    private final int year;
    private final List<Donation> donations;

    public TaxDocument(String donorName, int year, List<Donation> donations) {
        this.donorName = donorName;
        this.year = year;
        this.donations = List.copyOf(donations);
    }

    @Override
    public String getTitle() {
        return "Tax document " + year + " - " + donorName;
    }

    @Override
    protected String body() {
        StringBuilder text = new StringBuilder()
                .append(String.format("%-18s: %s%n", "Donor Name", donorName))
                .append(String.format("%-18s: %d%n%n", "Tax Year", year))
                .append(String.format("%-12s  %-20s  %20s%n", "Receipt No", "Method", "Amount"));
        BigDecimal total = BigDecimal.ZERO;
        for (Donation d : donations) {
            text.append(String.format("%-12s  %-20s  %20s%n", "#" + d.getId(), d.getDonationMethod().getLabel(),
                    String.format("EGP %,.2f", d.getAmount())));
            total = total.add(d.getAmount());
        }
        return text.append(String.format("%n%-18s: EGP %,.2f%n", "Total Donated", total)).toString();
    }
}
