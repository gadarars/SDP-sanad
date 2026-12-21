package com.sanad.model.beneficiary;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;

/**
 * MODEL: database access (CRUD) for programs, each read with its impact.
 */
@RegisterConstructorMapper(Program.class)
public interface ProgramRepository {

    String SELECT = "SELECT p.id, p.name, p.need, COALESCE(d.reached, 0) AS reached, "
            + "COALESCE(d.items, 0) AS items_distributed, s.first_score, s.latest_score FROM programs p "
            + "LEFT JOIN (SELECT program_id, COUNT(DISTINCT beneficiary_id) AS reached, SUM(quantity) AS items "
            + "FROM distributions WHERE program_id IS NOT NULL GROUP BY program_id) d ON d.program_id = p.id "
            + "LEFT JOIN (SELECT program_id, AVG(CASE WHEN first_rank = 1 THEN score END) AS first_score, "
            + "AVG(CASE WHEN latest_rank = 1 THEN score END) AS latest_score FROM (SELECT program_id, score, "
            + "ROW_NUMBER() OVER (PARTITION BY program_id, beneficiary_id ORDER BY assessed_on, id) AS first_rank, "
            + "ROW_NUMBER() OVER (PARTITION BY program_id, beneficiary_id ORDER BY assessed_on DESC, id DESC) AS latest_rank "
            + "FROM assessments) a GROUP BY program_id) s ON s.program_id = p.id ";

    @SqlUpdate("INSERT INTO programs(name, need) VALUES(:name, :need)")
    void add(@BindBean Program p);

    @SqlQuery(SELECT + "ORDER BY p.name")
    List<Program> findAll();

    @SqlQuery(SELECT + "WHERE p.id = :id")
    Optional<Program> findById(@Bind("id") int id);

    @SqlUpdate("UPDATE programs SET name=:name, need=:need WHERE id=:id")
    void update(@BindBean Program p);

    @SqlUpdate("DELETE FROM programs WHERE id=:id")
    void delete(@Bind("id") int id);
}
