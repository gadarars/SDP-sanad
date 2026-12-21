package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.event.Event;
import com.sanad.model.volunteer.Assignment;
import com.sanad.model.volunteer.AssignmentRepository;
import com.sanad.model.volunteer.Volunteer;
import com.sanad.model.volunteer.VolunteerRepository;
import com.sanad.model.volunteer.VolunteerTask;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** CONTROLLER: validates input from the view and calls the repository. */
public class AssignmentController {

    private static final int DUPLICATE_KEY = 1062;

    /** Staff see every assignment; a volunteer sees only their own. */
    public List<Assignment> getAll() {
        if (Session.getInstance().managesAllRecords()) return repo().findAll();
        Set<Integer> mine = volunteers().findAll().stream()
                .filter(v -> Session.getInstance().canSee(v.getUserId())).map(Volunteer::getId).collect(Collectors.toSet());
        return repo().findAll().stream().filter(a -> mine.contains(a.getVolunteerId())).toList();
    }

    public boolean canEdit() { return Session.getInstance().managesAllRecords(); }

    /** Volunteers with the skill who are free that day; those who prefer the event's category come first. */
    public List<Volunteer> suitableVolunteers(Event event, String skill) {
        if (event == null || event.getDate() == null || skill == null) return List.of();
        return suitable(event.getDate(), skill, v -> v.prefersCategory(event.getCategory()));
    }

    /** Volunteers with the task's skill who are free that day; those who prefer its type come first. */
    public List<Volunteer> suitableVolunteers(VolunteerTask task) {
        if (task == null) return List.of();
        return suitable(task.getDate(), task.getSkill(), v -> v.prefersTaskType(task.getSkill()));
    }

    /** {@code event} or {@code task}, not both; a task assignment uses the task's skill. */
    public void add(Volunteer volunteer, Event event, VolunteerTask task, String skill) {
        Assignment a = validated(0, volunteer, event, task, skill);
        unique(a, () -> repo().add(a));
    }

    public void update(int id, Volunteer volunteer, Event event, VolunteerTask task, String skill) {
        Assignment a = validated(id, volunteer, event, task, skill);
        Assignment stored = repo().findById(id).orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        boolean moved = stored.getVolunteerId() != a.getVolunteerId() || !Objects.equals(stored.getEventId(), a.getEventId())
                || !Objects.equals(stored.getTaskId(), a.getTaskId());
        if (moved && stored.getHours().signum() > 0)
            throw new IllegalArgumentException("Delete the logged hours before moving this assignment");
        unique(a, () -> repo().update(a));
    }

    public void delete(int id) {
        Session.getInstance().requireManager();
        repo().delete(id);
    }

    private static List<Volunteer> suitable(LocalDate date, String skill, Predicate<Volunteer> prefers) {
        return volunteers().findAll().stream()
                .filter(v -> v.hasSkill(skill) && v.isAvailableOn(date))
                .sorted(Comparator.comparing(v -> !prefers.test(v)))
                .toList();
    }

    private static Assignment validated(int id, Volunteer volunteer, Event event, VolunteerTask task, String skill) {
        Session.getInstance().requireManager();
        if (volunteer == null) throw new IllegalArgumentException("Volunteer is required");
        if (event == null && task == null) throw new IllegalArgumentException("Pick an event or a task");
        if (event != null && task != null) throw new IllegalArgumentException("Pick an event or a task, not both");
        if (task != null) skill = task.getSkill();
        if (skill == null) throw new IllegalArgumentException("Skill is required");
        if (event != null && event.getDate() == null)
            throw new IllegalArgumentException("Give event " + event.getName() + " a date before assigning volunteers");
        String activity = event != null ? event.getName() : task.getTitle();
        LocalDate date = event != null ? event.getDate() : task.getDate();
        Volunteer v = volunteers().findById(volunteer.getId())
                .orElseThrow(() -> new IllegalArgumentException("Volunteer not found"));
        if (!v.hasSkill(skill))
            throw new IllegalArgumentException(v.getName() + " does not have the skill " + skill);
        if (!v.isAvailableOn(date))
            throw new IllegalArgumentException(v.getName() + " is not available on "
                    + date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + "s");
        return new Assignment(id, v.getId(), v.getName(), event == null ? null : event.getId(),
                task == null ? null : task.getId(), activity, date, skill, null);
    }

    private static void unique(Assignment a, Runnable write) {
        try {
            write.run();
        } catch (UnableToExecuteStatementException e) {
            if (!(e.getCause() instanceof SQLException s && s.getErrorCode() == DUPLICATE_KEY)) throw e;
            throw new IllegalArgumentException(a.getVolunteerName() + " is already assigned to " + a.getActivity());
        }
    }

    private static AssignmentRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(AssignmentRepository.class);
    }

    private static VolunteerRepository volunteers() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(VolunteerRepository.class);
    }
}
