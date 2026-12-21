package com.sanad.model.beneficiary;

import java.time.LocalDate;

/**
 * MODEL: a staff assessment of a beneficiary in a program, scored from 1 to 5.
 */
public class Assessment {
    private int id;
    private int beneficiaryId;
    private int programId;
    private String programName;
    private LocalDate assessedOn;
    private int score;
    private String notes;

    public Assessment(int id, int beneficiaryId, int programId, String programName, LocalDate assessedOn, int score,
                      String notes) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.programId = programId;
        this.programName = programName;
        this.assessedOn = assessedOn;
        this.score = score;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public int getBeneficiaryId() {
        return beneficiaryId;
    }

    public int getProgramId() {
        return programId;
    }

    public String getProgramName() {
        return programName;
    }

    public LocalDate getAssessedOn() {
        return assessedOn;
    }

    public int getScore() {
        return score;
    }

    public String getNotes() {
        return notes;
    }
}
