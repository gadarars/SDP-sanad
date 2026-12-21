package com.sanad.model.beneficiary;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MODEL: a resource or service given to a beneficiary, optionally as part of a program.
 */
public class Distribution {
    private int id;
    private int beneficiaryId;
    private Integer programId;
    private String programName;
    private String item;
    private BigDecimal quantity;
    private LocalDate givenOn;

    public Distribution(int id, int beneficiaryId, Integer programId, String programName, String item, BigDecimal quantity,
                        LocalDate givenOn) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.programId = programId;
        this.programName = programName;
        this.item = item;
        this.quantity = quantity;
        this.givenOn = givenOn;
    }

    public int getId() {
        return id;
    }

    public int getBeneficiaryId() {
        return beneficiaryId;
    }

    public Integer getProgramId() {
        return programId;
    }

    public String getProgramName() {
        return programName;
    }

    public String getItem() {
        return item;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public LocalDate getGivenOn() {
        return givenOn;
    }
}
