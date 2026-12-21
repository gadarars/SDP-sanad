package com.sanad.model.beneficiary;

import org.jdbi.v3.core.mapper.reflect.JdbiConstructor;

import java.math.BigDecimal;

/**
 * MODEL: a program addressing one need type, with its measured impact.
 */
public class Program {
    private int id;
    private String name;
    private String need;
    private int reached;
    private BigDecimal itemsDistributed;
    private BigDecimal firstScore;
    private BigDecimal latestScore;

    /**
     * {@code firstScore} and {@code latestScore} average each beneficiary's first and latest assessment; null when none.
     */
    @JdbiConstructor
    public Program(int id, String name, String need, int reached, BigDecimal itemsDistributed, BigDecimal firstScore,
                   BigDecimal latestScore) {
        this.id = id;
        this.name = name;
        this.need = need;
        this.reached = reached;
        this.itemsDistributed = itemsDistributed;
        this.firstScore = firstScore;
        this.latestScore = latestScore;
    }

    public Program(int id, String name, String need) {
        this(id, name, need, 0, BigDecimal.ZERO, null, null);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNeed() {
        return need;
    }

    /** Number of beneficiaries who received a distribution from this program. */
    public int getReached() {
        return reached;
    }

    /** Total quantity given in this program's distributions. */
    public BigDecimal getItemsDistributed() {
        return itemsDistributed;
    }

    public BigDecimal getFirstScore() {
        return firstScore;
    }

    public BigDecimal getLatestScore() {
        return latestScore;
    }
}
