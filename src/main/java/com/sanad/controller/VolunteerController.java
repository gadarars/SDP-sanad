package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.document.VolunteerCertificate;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;
import com.sanad.model.user.UserType;
import com.sanad.model.volunteer.AssignmentRepository;
import com.sanad.model.volunteer.Volunteer;
import com.sanad.model.volunteer.VolunteerRepository;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

/** CONTROLLER: validates input from the view and calls the repository. */
public class VolunteerController {

    private static final String SKILL_KIND = "VOLUNTEER_SKILL";
    private static final String CATEGORY_KIND = "EVENT_CATEGORY";
    private static final int DUPLICATE_KEY = 1062;

    private final LookupController lookups = new LookupController();

    /** Staff see every volunteer; a volunteer sees only their own profile. */
    public List<Volunteer> getAll() {
        return repo().findAll().stream().filter(v -> Session.getInstance().canSee(v.getUserId())).toList();
    }

    public List<User> getVolunteerUsers() {
        User me = Session.getInstance().getCurrentUser();
        if (!me.managesAllRecords()) return List.of(me);
        return users().findAll().stream().filter(u -> u.getType() == UserType.VOLUNTEER).toList();
    }

    public List<String> getSkills() { return lookups.getNames(SKILL_KIND); }

    public List<String> getCategories() { return lookups.getNames(CATEGORY_KIND); }

    /** {@code taskTypes} are the skills of the tasks the volunteer prefers. */
    public void add(String name, User user, List<String> skills, Collection<DayOfWeek> days, List<String> categories,
                    List<String> taskTypes) {
        Volunteer v = validated(0, name, user, skills, days, categories, taskTypes);
        uniqueUser(user, () -> repo().add(v));
    }

    public void update(int id, String name, User user, List<String> skills, Collection<DayOfWeek> days,
                       List<String> categories, List<String> taskTypes) {
        find(id);
        Volunteer v = validated(id, name, user, skills, days, categories, taskTypes);
        uniqueUser(user, () -> repo().update(v));
    }

    public void delete(int id) {
        find(id);
        repo().delete(id);
    }

    /** TEMPLATE METHOD: the volunteer's certificate of service. */
    public VolunteerCertificate certificate(int volunteerId) {
        Volunteer v = find(volunteerId);
        if (v.getTotalHours().signum() == 0) throw new IllegalArgumentException(v.getName() + " has no logged hours yet");
        return new VolunteerCertificate(v, assignments().findByVolunteer(volunteerId));
    }

    private Volunteer validated(int id, String name, User user, List<String> skills, Collection<DayOfWeek> days,
                                List<String> categories, List<String> taskTypes) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (name.strip().length() > 255) throw new IllegalArgumentException("Name must be at most 255 characters");
        if (user == null) throw new IllegalArgumentException("Pick the user this volunteer logs in as");
        Session.getInstance().requireOwner(user.getId());
        boolean isVolunteer = users().findById(user.getId()).map(u -> u.getType() == UserType.VOLUNTEER).orElse(false);
        if (!isVolunteer) throw new IllegalArgumentException("User " + user.getUsername() + " is not a volunteer user");
        List<String> knownSkills = getSkills();
        String skillText = csv(skills, knownSkills, "skill");
        String dayText = days.isEmpty() ? null
                : EnumSet.copyOf(days).stream().map(DayOfWeek::name).collect(Collectors.joining(","));
        return new Volunteer(id, user.getId(), user.getUsername(), name.strip(), skillText, dayText,
                csv(categories, getCategories(), "event category"), csv(taskTypes, knownSkills, "task type"), null);
    }

    /** The picked lookup names in lookup order, comma-separated; null when none are picked. */
    private static String csv(List<String> picked, List<String> known, String what) {
        for (String name : picked) {
            if (!known.contains(name)) throw new IllegalArgumentException("Unknown " + what + " " + name);
        }
        String text = picked.isEmpty() ? null : known.stream().filter(picked::contains).collect(Collectors.joining(","));
        if (text != null && text.length() > 255) throw new IllegalArgumentException("Too many " + what + "s");
        return text;
    }

    private static Volunteer find(int id) {
        Volunteer v = repo().findById(id).orElseThrow(() -> new IllegalArgumentException("Volunteer not found"));
        Session.getInstance().requireOwner(v.getUserId());
        return v;
    }

    private static void uniqueUser(User user, Runnable write) {
        try {
            write.run();
        } catch (UnableToExecuteStatementException e) {
            if (!(e.getCause() instanceof SQLException s && s.getErrorCode() == DUPLICATE_KEY)) throw e;
            throw new IllegalArgumentException("User " + user.getUsername() + " is already linked to another volunteer");
        }
    }

    private static VolunteerRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(VolunteerRepository.class);
    }

    private static AssignmentRepository assignments() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(AssignmentRepository.class);
    }

    private static UserRepository users() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(UserRepository.class);
    }
}
