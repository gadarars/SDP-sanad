package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.beneficiary.BeneficiaryService;
import com.sanad.model.beneficiary.BeneficiaryServiceProxy;
import com.sanad.model.beneficiary.Program;
import com.sanad.model.beneficiary.ProgramRepository;
import com.sanad.model.document.ImpactReport;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * CONTROLLER: validates input from the view and calls the repository.
 */
public class ProgramController {

    private static final String NEED_KIND = "NEED_TYPE";

    private final LookupController lookups = new LookupController();

    /** PROXY: changes go through the proxy, which allows only staff. */
    private final BeneficiaryService service = new BeneficiaryServiceProxy();

    /** Every program with its impact. */
    public List<Program> getAll() {
        return repo().findAll();
    }

    public boolean canEdit() {
        return Session.getInstance().managesAllRecords();
    }

    public List<String> getNeedTypes() {
        return lookups.getNames(NEED_KIND);
    }

    public void add(String name, String need) {
        Program p = validated(0, name, need);
        uniqueName(p, () -> service.addProgram(p));
    }

    public void update(int id, String name, String need) {
        find(id);
        Program p = validated(id, name, need);
        uniqueName(p, () -> service.updateProgram(p));
    }

    public void delete(int id) {
        service.deleteProgram(id);
    }

    /** TEMPLATE METHOD: the impact report of one program. */
    public ImpactReport impactReport(int id) {
        return new ImpactReport(find(id));
    }

    private static Program find(int id) {
        return repo().findById(id).orElseThrow(() -> new IllegalArgumentException("Program not found"));
    }

    private Program validated(int id, String name, String need) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (name.strip().length() > 255) throw new IllegalArgumentException("Name must be at most 255 characters");
        if (need == null || need.isBlank()) throw new IllegalArgumentException("Need type is required");
        if (!getNeedTypes().contains(need))
            throw new IllegalArgumentException("'" + need + "' is not in the " + NEED_KIND + " lookup list");
        return new Program(id, name.strip(), need);
    }

    private static void uniqueName(Program p, Runnable write) {
        try {
            write.run();
        } catch (UnableToExecuteStatementException e) {
            if (!(e.getCause() instanceof SQLIntegrityConstraintViolationException)) throw e;
            throw new IllegalArgumentException("A program called " + p.getName() + " already exists");
        }
    }

    private static ProgramRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(ProgramRepository.class);
    }
}
