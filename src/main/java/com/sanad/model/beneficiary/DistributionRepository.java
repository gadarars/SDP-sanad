package com.sanad.model.beneficiary;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;

/**
 * MODEL: database access (CRUD) for distributions.
 */
@RegisterConstructorMapper(Distribution.class)
public interface DistributionRepository {

    @SqlUpdate("INSERT INTO distributions(beneficiary_id, program_id, item, quantity, given_on) "
            + "VALUES(:beneficiaryId, :programId, :item, :quantity, :givenOn)")
    void add(@BindBean Distribution d);

    @SqlQuery("SELECT d.*, p.name AS program_name FROM distributions d LEFT JOIN programs p ON p.id = d.program_id "
            + "WHERE d.beneficiary_id = :beneficiaryId ORDER BY d.given_on DESC, d.id DESC")
    List<Distribution> findByBeneficiary(@Bind("beneficiaryId") int beneficiaryId);

    @SqlUpdate("UPDATE distributions SET program_id=:programId, item=:item, quantity=:quantity, given_on=:givenOn "
            + "WHERE id=:id")
    void update(@BindBean Distribution d);

    @SqlUpdate("DELETE FROM distributions WHERE id=:id")
    void delete(int id);
}
