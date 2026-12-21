package com.sanad.model.event;

import com.sanad.model.user.User;
import com.sanad.model.user.UserMapper;
import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import java.util.List;
import java.util.Optional;

/** MODEL: database access (CRUD) for event registrations. */
@RegisterConstructorMapper(Registration.class)
public interface RegistrationRepository {

    String SELECT = "SELECT r.id, r.event_id, e.name AS event_name, e.date AS event_date, r.user_id, u.username, r.attended, r.ticket_code "
            + "FROM event_registrations r JOIN events e ON e.id = r.event_id JOIN users u ON u.id = r.user_id ";

    @SqlUpdate("INSERT INTO event_registrations(event_id, user_id, ticket_code) VALUES(:eventId, :userId, :ticketCode)")
    @GetGeneratedKeys
    int add(@BindBean Registration r);

    @SqlQuery(SELECT + "ORDER BY e.date, e.name, u.username")
    List<Registration> findAll();

    @SqlQuery(SELECT + "WHERE r.event_id = :eventId ORDER BY u.username")
    List<Registration> findByEvent(int eventId);

    /** The registered users themselves, so they can be notified. */
    @SqlQuery("SELECT u.* FROM users u JOIN event_registrations r ON r.user_id = u.id WHERE r.event_id = :eventId")
    @RegisterRowMapper(UserMapper.class)
    List<User> findAttendees(int eventId);

    /** Attendance and the reminder are cleared when the registration moves to another event or user. */
    @SqlUpdate("UPDATE event_registrations SET attended = (attended AND event_id = :eventId AND user_id = :userId), "
            + "reminded = (reminded AND event_id = :eventId AND user_id = :userId), event_id=:eventId, user_id=:userId WHERE id=:id")
    void update(@BindBean Registration r);

    @SqlQuery(SELECT + "WHERE r.ticket_code = :code")
    Optional<Registration> findByTicketCode(String code);

    @SqlUpdate("UPDATE event_registrations SET attended = TRUE WHERE id=:id")
    void markAttended(int id);

    /** Registrations not yet reminded for events in the next {@code days} days that are still going ahead. */
    @SqlQuery(SELECT + "WHERE NOT r.reminded AND e.date BETWEEN CURDATE() AND CURDATE() + INTERVAL :days DAY "
            + "AND e.status NOT IN ('CANCELLED', 'COMPLETED') ORDER BY e.date, u.username")
    List<Registration> findDueReminders(int days);

    @SqlUpdate("UPDATE event_registrations SET reminded = TRUE WHERE id=:id")
    void markReminded(int id);

    @SqlUpdate("DELETE FROM event_registrations WHERE id=:id")
    void delete(int id);
}
