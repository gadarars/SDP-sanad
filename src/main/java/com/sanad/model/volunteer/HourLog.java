package com.sanad.model.volunteer;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MODEL: hours a volunteer worked on one assignment.
 */
public class HourLog {
    private int id;
    private int assignmentId;
    private String volunteerName;
    private String activity;
    private LocalDate date;
    private BigDecimal hours;

    public HourLog(int id, int assignmentId, String volunteerName, String activity, LocalDate date, BigDecimal hours) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.volunteerName = volunteerName;
        this.activity = activity;
        this.date = date;
        this.hours = hours;
    }

    public int getId() {
        return id;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public String getVolunteerName() {
        return volunteerName;
    }

    public String getActivity() {
        return activity;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getHours() {
        return hours;
    }
}
