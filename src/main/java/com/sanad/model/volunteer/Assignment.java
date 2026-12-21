package com.sanad.model.volunteer;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MODEL: a volunteer assigned to an event or to a task.
 */
public class Assignment {
    private int id;
    private int volunteerId;
    private String volunteerName;
    private Integer eventId;
    private Integer taskId;
    private String activity;
    private LocalDate date;
    private String skill;
    private BigDecimal hours;

    /** One of {@code eventId} and {@code taskId} is set; {@code activity} is the event's name or the task's title. */
    public Assignment(int id, int volunteerId, String volunteerName, Integer eventId, Integer taskId, String activity,
                      LocalDate date, String skill, BigDecimal hours) {
        this.id = id;
        this.volunteerId = volunteerId;
        this.volunteerName = volunteerName;
        this.eventId = eventId;
        this.taskId = taskId;
        this.activity = activity;
        this.date = date;
        this.skill = skill;
        this.hours = hours;
    }

    public int getId() {
        return id;
    }

    public int getVolunteerId() {
        return volunteerId;
    }

    public String getVolunteerName() {
        return volunteerName;
    }

    public Integer getEventId() {
        return eventId;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public String getActivity() {
        return activity;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSkill() {
        return skill;
    }

    public BigDecimal getHours() {
        return hours;
    }
}
