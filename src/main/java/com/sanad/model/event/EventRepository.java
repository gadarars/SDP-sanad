package com.sanad.model.event;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import java.util.List;
import java.util.Optional;

/** MODEL: database access (CRUD) for events. */
@RegisterConstructorMapper(Event.class)
public interface EventRepository {

    String SELECT = "SELECT e.*, (SELECT COUNT(*) FROM event_registrations r WHERE r.event_id = e.id) AS registered FROM events e ";

    /** New events start as drafts (the column's default). */
    @SqlUpdate("INSERT INTO events(name, date, location, category, capacity, ticket_price) "
            + "VALUES(:name, :date, :location, :category, :capacity, :ticketPrice)")
    void add(@BindBean Event e);

    @SqlQuery(SELECT + "ORDER BY e.date IS NULL, e.date, e.id")
    List<Event> findAll();

    @SqlQuery(SELECT + "WHERE e.id = :id")
    Optional<Event> findById(int id);

    @SqlUpdate("UPDATE events SET name=:name, date=:date, location=:location, category=:category, capacity=:capacity, "
            + "ticket_price=:ticketPrice WHERE id=:id")
    void update(@BindBean Event e);

    /** STATE: stores the event's current state after an action moved it. */
    @SqlUpdate("UPDATE events SET status=:status WHERE id=:id")
    void updateStatus(@BindBean Event e);

    @SqlUpdate("DELETE FROM events WHERE id=:id")
    void delete(int id);
}
