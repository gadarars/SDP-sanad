package com.sanad.model.volunteer;

import com.sanad.model.user.User;
import com.sanad.model.user.UserMapper;
import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import java.util.List;
import java.util.Optional;

/** MODEL: database access (CRUD) for volunteer assignments. */
@RegisterConstructorMapper(Assignment.class)
public interface AssignmentRepository {

    String SELECT = "SELECT a.id, a.volunteer_id, v.name AS volunteer_name, a.event_id, a.task_id, "
            + "COALESCE(e.name, t.title) AS activity, COALESCE(e.date, t.date) AS date, a.skill, "
            + "(SELECT COALESCE(SUM(h.hours), 0) FROM volunteer_hours h WHERE h.assignment_id = a.id) AS hours "
            + "FROM volunteer_assignments a JOIN volunteers v ON v.id = a.volunteer_id "
            + "LEFT JOIN events e ON e.id = a.event_id LEFT JOIN volunteer_tasks t ON t.id = a.task_id ";

    @SqlUpdate("INSERT INTO volunteer_assignments(volunteer_id, event_id, task_id, skill) "
            + "VALUES(:volunteerId, :eventId, :taskId, :skill)")
    void add(@BindBean Assignment a);

    @SqlQuery(SELECT + "ORDER BY COALESCE(e.date, t.date) DESC, a.id")
    List<Assignment> findAll();

    @SqlQuery(SELECT + "WHERE a.id = :id")
    Optional<Assignment> findById(int id);

    @SqlQuery(SELECT + "WHERE a.volunteer_id = :volunteerId ORDER BY COALESCE(e.date, t.date), a.id")
    List<Assignment> findByVolunteer(int volunteerId);

    /** The users behind the volunteers assigned to an event, so they can be notified. */
    @SqlQuery("SELECT DISTINCT u.* FROM users u JOIN volunteers v ON v.user_id = u.id "
            + "JOIN volunteer_assignments a ON a.volunteer_id = v.id WHERE a.event_id = :eventId")
    @RegisterRowMapper(UserMapper.class)
    List<User> findAssignedUsers(int eventId);

    @SqlUpdate("UPDATE volunteer_assignments SET volunteer_id=:volunteerId, event_id=:eventId, task_id=:taskId, skill=:skill "
            + "WHERE id=:id")
    void update(@BindBean Assignment a);

    @SqlUpdate("DELETE FROM volunteer_assignments WHERE id=:id")
    void delete(int id);
}
