package com.sanad.model.beneficiary;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;

/**
 * MODEL: database access (CRUD) for assessments.
 */
@RegisterConstructorMapper(Assessment.class)
public interface AssessmentRepository {

    @SqlUpdate("INSERT INTO assessments(beneficiary_id, program_id, assessed_on, score, notes) "
            + "VALUES(:beneficiaryId, :programId, :assessedOn, :score, :notes)")
    void add(@BindBean Assessment a);

    @SqlQuery("SELECT a.*, p.name AS program_name FROM assessments a JOIN programs p ON p.id = a.program_id "
            + "WHERE a.beneficiary_id = :beneficiaryId ORDER BY a.assessed_on DESC, a.id DESC")
    List<Assessment> findByBeneficiary(@Bind("beneficiaryId") int beneficiaryId);

    @SqlUpdate("UPDATE assessments SET program_id=:programId, assessed_on=:assessedOn, score=:score, notes=:notes "
            + "WHERE id=:id")
    void update(@BindBean Assessment a);

    @SqlUpdate("DELETE FROM assessments WHERE id=:id")
    void delete(@Bind("id") int id);
}
