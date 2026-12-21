package com.sanad.model.beneficiary;

import com.sanad.auth.Session;

/**
 * PROXY PATTERN (Protection Proxy).
 * Creates the real service; staff reach all of it, a beneficiary may only update their own record.
 */
public class BeneficiaryServiceProxy implements BeneficiaryService {
    private final RealBeneficiaryService realService;

    public BeneficiaryServiceProxy() {
        this.realService = new RealBeneficiaryService();
    }

    @Override
    public void addBeneficiary(Beneficiary b) {
        requireStaff();
        realService.addBeneficiary(b);
    }

    /**
     * A beneficiary may update only their own record, which stays linked to their own account.
     */
    @Override
    public void updateBeneficiary(Beneficiary b) {
        Beneficiary stored = realService.getBeneficiary(b.getId());
        Session.getInstance().requireOwner(stored.getUserId());
        Beneficiary allowed = Session.getInstance().managesAllRecords() ? b
                : new Beneficiary(b.getId(), b.getName(), b.getNeed(), b.getContact(), stored.getUserId());
        realService.updateBeneficiary(allowed);
    }

    @Override
    public void deleteBeneficiary(int id) {
        requireStaff();
        realService.deleteBeneficiary(id);
    }

    @Override
    public void addDistribution(Distribution d) {
        requireStaff();
        realService.addDistribution(d);
    }

    @Override
    public void updateDistribution(Distribution d) {
        requireStaff();
        realService.updateDistribution(d);
    }

    @Override
    public void deleteDistribution(int id) {
        requireStaff();
        realService.deleteDistribution(id);
    }

    @Override
    public void addProgram(Program p) {
        requireStaff();
        realService.addProgram(p);
    }

    @Override
    public void updateProgram(Program p) {
        requireStaff();
        realService.updateProgram(p);
    }

    @Override
    public void deleteProgram(int id) {
        requireStaff();
        realService.deleteProgram(id);
    }

    @Override
    public void addAssessment(Assessment a) {
        requireStaff();
        realService.addAssessment(a);
    }

    @Override
    public void updateAssessment(Assessment a) {
        requireStaff();
        realService.updateAssessment(a);
    }

    @Override
    public void deleteAssessment(int id) {
        requireStaff();
        realService.deleteAssessment(id);
    }

    private static void requireStaff() {
        if (!Session.getInstance().managesAllRecords()) throw new IllegalArgumentException("Only staff can do this");
    }
}
