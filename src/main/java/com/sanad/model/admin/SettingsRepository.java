package com.sanad.model.admin;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

/**
 * MODEL: database access for the single row of organization settings.
 */
@RegisterConstructorMapper(OrganizationSettings.class)
public interface SettingsRepository {

    @SqlQuery("SELECT name, address, tax_number FROM organization_settings WHERE id = 1")
    OrganizationSettings get();

    @SqlUpdate("UPDATE organization_settings SET name=:name, address=:address, tax_number=:taxNumber WHERE id = 1")
    void update(@BindBean OrganizationSettings s);
}
