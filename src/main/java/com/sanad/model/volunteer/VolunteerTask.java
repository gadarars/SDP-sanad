package com.sanad.model.volunteer;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MODEL: volunteer work on a date that is not part of an event.
 */
public class VolunteerTask {
    private int id;
    private String title;
    private LocalDate date;
    private String skill;
    private BigDecimal estimatedHours;

    /** {@code skill} is the VOLUNTEER_SKILL the task needs, which is also its type. */
    public VolunteerTask(int id, String title, LocalDate date, String skill, BigDecimal estimatedHours) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.skill = skill;
        this.estimatedHours = estimatedHours;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSkill() {
        return skill;
    }

    public BigDecimal getEstimatedHours() {
        return estimatedHours;
    }
}
