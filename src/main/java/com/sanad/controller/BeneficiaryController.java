package com.sanad.controller;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.beneficiary.Assessment;
import com.sanad.model.beneficiary.AssessmentRepository;
import com.sanad.model.beneficiary.Beneficiary;
import com.sanad.model.beneficiary.BeneficiaryRepository;
import com.sanad.model.beneficiary.BeneficiaryService;
import com.sanad.model.beneficiary.BeneficiaryServiceProxy;
import com.sanad.model.beneficiary.Distribution;
import com.sanad.model.beneficiary.DistributionRepository;
import com.sanad.model.beneficiary.Program;
import com.sanad.model.beneficiary.ProgramRepository;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;
import com.sanad.model.user.UserType;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;

import java.math.BigDecimal;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;

/**
 * CONTROLLER: validates input from the view and calls the repository.
 */
public class BeneficiaryController {

    private static final String NEED_KIND = "NEED_TYPE";

    /**
     * Largest quantity the DECIMAL(10,2) column holds.
     */
    private static final BigDecimal MAX_QUANTITY = new BigDecimal("99999999.99");

    private final LookupController lookups = new LookupController();

    /** PROXY: protected operations go through the proxy, which checks who is logged in. */
    private final BeneficiaryService service = new BeneficiaryServiceProxy();

    /** Staff see every beneficiary; a beneficiary sees only their own record. */
    public List<Beneficiary> getAll() {
        return repo().findAll().stream().filter(b -> Session.getInstance().canSee(b.getUserId())).toList();
    }

    public boolean canEdit() {
        return Session.getInstance().managesAllRecords();
    }

    public List<String> getNeedTypes() {
        return lookups.getNames(NEED_KIND);
    }

    public List<User> getBeneficiaryUsers() {
        User me = Session.getInstance().getCurrentUser();
        if (!me.managesAllRecords()) return List.of(me);
        return userRepo().findAll().stream().filter(u -> u.getType() == UserType.BENEFICIARY).toList();
    }

    public void add(String name, String need, String contact, Integer userId) {
        Beneficiary b = validated(0, name, need, contact, userId);
        uniqueUser(() -> service.addBeneficiary(b));
    }

    public void update(int id, String name, String need, String contact, Integer userId) {
        Beneficiary b = validated(id, name, need, contact, userId);
        uniqueUser(() -> service.updateBeneficiary(b));
    }

    public void delete(int id) {
        service.deleteBeneficiary(id);
    }

    public List<Distribution> getHistory(int beneficiaryId) {
        find(beneficiaryId);
        return distributions().findByBeneficiary(beneficiaryId);
    }

    public List<Program> getPrograms() {
        return programs().findAll();
    }

    /** {@code program} is optional. */
    public void addDistribution(int beneficiaryId, Program program, String item, BigDecimal quantity, LocalDate givenOn) {
        if (beneficiaryId <= 0) throw new IllegalArgumentException("Select a beneficiary first");
        service.addDistribution(validatedDistribution(0, beneficiaryId, program, item, quantity, givenOn));
    }

    public void updateDistribution(int id, Program program, String item, BigDecimal quantity, LocalDate givenOn) {
        service.updateDistribution(validatedDistribution(id, 0, program, item, quantity, givenOn));
    }

    public void deleteDistribution(int id) {
        service.deleteDistribution(id);
    }

    public List<Assessment> getAssessments(int beneficiaryId) {
        find(beneficiaryId);
        return assessments().findByBeneficiary(beneficiaryId);
    }

    public void addAssessment(int beneficiaryId, Program program, LocalDate assessedOn, Integer score, String notes) {
        if (beneficiaryId <= 0) throw new IllegalArgumentException("Select a beneficiary first");
        service.addAssessment(validatedAssessment(0, beneficiaryId, program, assessedOn, score, notes));
    }

    public void updateAssessment(int id, Program program, LocalDate assessedOn, Integer score, String notes) {
        service.updateAssessment(validatedAssessment(id, 0, program, assessedOn, score, notes));
    }

    public void deleteAssessment(int id) {
        service.deleteAssessment(id);
    }

    private Beneficiary find(int id) {
        return getAll().stream().filter(b -> b.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary not found"));
    }

    private Beneficiary validated(int id, String name, String need, String contact, Integer userId) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (name.strip().length() > 255) throw new IllegalArgumentException("Name must be at most 255 characters");
        if (need == null || need.isBlank()) throw new IllegalArgumentException("Need type is required");
        if (!getNeedTypes().contains(need))
            throw new IllegalArgumentException("'" + need + "' is not in the " + NEED_KIND + " lookup list");
        String contactText = contact == null || contact.isBlank() ? null : contact.strip();
        if (contactText != null && contactText.length() > 255)
            throw new IllegalArgumentException("Contact must be at most 255 characters");
        if (userId != null) {
            boolean beneficiaryUser = userRepo().findById(userId).map(u -> u.getType() == UserType.BENEFICIARY).orElse(false);
            if (!beneficiaryUser) throw new IllegalArgumentException("The linked user must be a beneficiary user");
        }
        return new Beneficiary(id, name.strip(), need, contactText, userId);
    }

    private static void uniqueUser(Runnable write) {
        try {
            write.run();
        } catch (UnableToExecuteStatementException e) {
            if (!(e.getCause() instanceof SQLIntegrityConstraintViolationException)) throw e;
            throw new IllegalArgumentException("That user is already linked to another beneficiary");
        }
    }

    private static Assessment validatedAssessment(int id, int beneficiaryId, Program program, LocalDate assessedOn,
                                                  Integer score, String notes) {
        if (program == null) throw new IllegalArgumentException("Program is required");
        if (assessedOn == null) throw new IllegalArgumentException("Date is required");
        if (assessedOn.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date cannot be in the future");
        if (score == null || score < 1 || score > 5) throw new IllegalArgumentException("Score must be from 1 to 5");
        String notesText = notes == null || notes.isBlank() ? null : notes.strip();
        if (notesText != null && notesText.length() > 255) throw new IllegalArgumentException("Notes must be at most 255 characters");
        return new Assessment(id, beneficiaryId, program.getId(), program.getName(), assessedOn, score, notesText);
    }

    private static Distribution validatedDistribution(int id, int beneficiaryId, Program program, String item,
                                                      BigDecimal quantity, LocalDate givenOn) {
        if (item == null || item.isBlank()) throw new IllegalArgumentException("What was given is required");
        if (item.strip().length() > 255) throw new IllegalArgumentException("What was given must be at most 255 characters");
        if (quantity == null) throw new IllegalArgumentException("How much is required");
        if (quantity.signum() <= 0) throw new IllegalArgumentException("How much must be more than 0");
        if (quantity.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("How much can have at most 2 decimal places");
        if (quantity.compareTo(MAX_QUANTITY) > 0) throw new IllegalArgumentException("How much must be at most 99,999,999.99");
        if (givenOn == null) throw new IllegalArgumentException("Date is required");
        if (givenOn.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date cannot be in the future");
        return new Distribution(id, beneficiaryId, program == null ? null : program.getId(),
                program == null ? null : program.getName(), item.strip(), quantity, givenOn);
    }

    private static BeneficiaryRepository repo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(BeneficiaryRepository.class);
    }

    private static DistributionRepository distributions() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(DistributionRepository.class);
    }

    private static ProgramRepository programs() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(ProgramRepository.class);
    }

    private static AssessmentRepository assessments() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(AssessmentRepository.class);
    }

    private static UserRepository userRepo() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(UserRepository.class);
    }
}
