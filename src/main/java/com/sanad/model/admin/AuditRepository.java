package com.sanad.model.admin;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.time.LocalDate;
import java.util.List;

/**
 * MODEL: database access for the audit log. Entries are only added and read, never changed.
 */
@RegisterConstructorMapper(AuditEntry.class)
public interface AuditRepository {

    @SqlUpdate("INSERT INTO audit_log(username, action, record, done_at) VALUES(:username, :action, :record, :doneAt)")
    void add(@BindBean AuditEntry e);

    /**
     * Newest first. A null {@code username} or {@code day} means any.
     */
    @SqlQuery("SELECT * FROM audit_log WHERE (:username IS NULL OR username = :username) "
            + "AND (:day IS NULL OR DATE(done_at) = :day) ORDER BY id DESC")
    List<AuditEntry> find(@Bind("username") String username, @Bind("day") LocalDate day);

    @SqlQuery("SELECT * FROM audit_log ORDER BY id DESC LIMIT :count")
    List<AuditEntry> findLatest(@Bind("count") int count);

    @SqlQuery("SELECT DISTINCT username FROM audit_log ORDER BY username")
    List<String> findUsernames();
}
