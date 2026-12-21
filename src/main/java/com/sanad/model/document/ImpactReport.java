package com.sanad.model.document;

import com.sanad.model.beneficiary.Program;

import java.math.BigDecimal;

/**
 * TEMPLATE METHOD PATTERN (Concrete Class): the impact of one program on its beneficiaries.
 */
public class ImpactReport extends GeneratedDocument {
    private final Program program;

    public ImpactReport(Program program) {
        this.program = program;
    }

    @Override
    public String getTitle() {
        return "Impact report - " + program.getName();
    }

    @Override
    protected String body() {
        return String.format("%-26s: %s%n", "Program", program.getName())
                + String.format("%-26s: %s%n%n", "Need addressed", program.getNeed())
                + String.format("%-26s: %d%n", "Beneficiaries reached", program.getReached())
                + String.format("%-26s: %s%n", "Items distributed", program.getItemsDistributed().stripTrailingZeros().toPlainString())
                + String.format("%-26s: %s%n", "Average first score", score(program.getFirstScore()))
                + String.format("%-26s: %s%n", "Average latest score", score(program.getLatestScore()));
    }

    private static String score(BigDecimal score) {
        return score == null ? "no assessments yet" : String.format("%.2f / 5", score);
    }
}
