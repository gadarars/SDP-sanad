package com.sanad.model.beneficiary;

import com.sanad.db.DatabaseConnection;

/**
 * PROXY PATTERN (Real Subject): changes beneficiaries, distributions, programs and assessments in the database.
 * It has no access checks, so only BeneficiaryServiceProxy creates and uses it.
 */
class RealBeneficiaryService implements BeneficiaryService {

    @Override
    public void addBeneficiary(Beneficiary b) {
        beneficiaries().add(b);
    }

    Beneficiary getBeneficiary(int id) {
        return beneficiaries().findAll().stream().filter(b -> b.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary not found"));
    }

    @Override
    public void updateBeneficiary(Beneficiary b) {
        beneficiaries().update(b);
    }

    @Override
    public void deleteBeneficiary(int id) {
        beneficiaries().delete(id);
    }

    @Override
    public void addDistribution(Distribution d) {
        distributions().add(d);
    }

    @Override
    public void updateDistribution(Distribution d) {
        distributions().update(d);
    }

    @Override
    public void deleteDistribution(int id) {
        distributions().delete(id);
    }

    @Override
    public void addProgram(Program p) {
        programs().add(p);
    }

    @Override
    public void updateProgram(Program p) {
        programs().update(p);
    }

    @Override
    public void deleteProgram(int id) {
        programs().delete(id);
    }

    @Override
    public void addAssessment(Assessment a) {
        assessments().add(a);
    }

    @Override
    public void updateAssessment(Assessment a) {
        assessments().update(a);
    }

    @Override
    public void deleteAssessment(int id) {
        assessments().delete(id);
    }

    private static BeneficiaryRepository beneficiaries() {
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
}
