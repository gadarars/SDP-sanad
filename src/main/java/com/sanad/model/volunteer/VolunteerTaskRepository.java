package com.sanad.model.volunteer;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import java.util.List;
import java.util.Optional;

/** MODEL: database access (CRUD) for volunteer tasks. */
@RegisterConstructorMapper(VolunteerTask.class)
public interface VolunteerTaskRepository {

    @SqlUpdate("INSERT INTO volunteer_tasks(title, date, skill, estimated_hours) VALUES(:title, :date, :skill, :estimatedHours)")
    void add(@BindBean VolunteerTask t);

    @SqlQuery("SELECT * FROM volunteer_tasks ORDER BY date DESC, id")
    List<VolunteerTask> findAll();

    @SqlQuery("SELECT * FROM volunteer_tasks WHERE id = :id")
    Optional<VolunteerTask> findById(int id);

    @SqlUpdate("UPDATE volunteer_tasks SET title=:title, date=:date, skill=:skill, estimated_hours=:estimatedHours WHERE id=:id")
    void update(@BindBean VolunteerTask t);

    @SqlUpdate("DELETE FROM volunteer_tasks WHERE id=:id")
    void delete(int id);
}
