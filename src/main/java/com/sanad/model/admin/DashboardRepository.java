package com.sanad.model.admin;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.time.LocalDate;

/**
 * MODEL: counts records of several modules for the admin dashboard.
 */
@RegisterConstructorMapper(DashboardCounts.class)
public interface DashboardRepository {

    /**
     * A volunteer is active unless their account is deactivated.
     */
    @SqlQuery("SELECT (SELECT COUNT(*) FROM volunteers v LEFT JOIN users u ON u.id = v.user_id "
            + "WHERE COALESCE(u.active, TRUE)) AS active_volunteers, "
            + "(SELECT COUNT(*) FROM events WHERE date >= :today) AS upcoming_events, "
            + "(SELECT COUNT(DISTINCT beneficiary_id) FROM distributions WHERE given_on >= :monthStart) AS beneficiaries_served")
    DashboardCounts count(@Bind("today") LocalDate today, @Bind("monthStart") LocalDate monthStart);
}
