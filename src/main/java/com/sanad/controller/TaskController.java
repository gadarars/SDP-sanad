package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.volunteer.VolunteerTask;
import com.sanad.model.volunteer.VolunteerTaskRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** CONTROLLER: validates input from the view and calls the repository. */
public class TaskController {

    /** Most hours a task may be estimated at. */
    private static final BigDecimal MAX_HOURS = new BigDecimal("999.99");

    private final VolunteerController volunteers = new VolunteerController();

    public List<VolunteerTask> getAll() {
        return repo().findAll();
    }

    public boolean canEdit() { return Session.getInstance().managesAllRecords(); }

    public List<String> getSkills() { return volunteers.getSkills(); }

    public void add(String title, LocalDate date, String skill, BigDecimal estimatedHours) {
        repo().add(validated(0, title, date, skill, estimatedHours));
    }

    public void update(int id, String title, LocalDate date, String skill, BigDecimal estimatedHours) {
        VolunteerTask t = validated(id, title, date, skill, estimatedHours);
        repo().findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found"));
        repo().update(t);
    }

    public void delete(int id) {
        Session.getInstance().requireManager();
        repo().delete(id);
    }

    private VolunteerTask validated(int id, String title, LocalDate date, String skill, BigDecimal estimatedHours) {
        Session.getInstance().requireManager();
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title is required");
        if (title.strip().length() > 255) throw new IllegalArgumentException("Title must be at most 255 characters");
        if (date == null) throw new IllegalArgumentException("Date is required");
        if (skill == null) throw new IllegalArgumentException("Required skill is required");
        if (!getSkills().contains(skill)) throw new IllegalArgumentException("Unknown skill " + skill);
        if (estimatedHours.signum() <= 0) throw new IllegalArgumentException("Estimated hours must be positive");
        if (estimatedHours.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Estimated hours can have at most 2 decimal places");
        if (estimatedHours.compareTo(MAX_HOURS) > 0) throw new IllegalArgumentException("Estimated hours must be at most 999.99");
        return new VolunteerTask(id, title.strip(), date, skill, estimatedHours);
    }

    private static VolunteerTaskRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(VolunteerTaskRepository.class);
    }
}
