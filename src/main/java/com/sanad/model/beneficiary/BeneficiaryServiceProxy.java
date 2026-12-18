package com.sanad.model.beneficiary;

import com.sanad.auth.Session;

/**
 * PROXY PATTERN (Protection Proxy).
 * Lets only staff and admins reach the real service.
 */
public class BeneficiaryServiceProxy implements BeneficiaryService {
    private final BeneficiaryService realService;

    public BeneficiaryServiceProxy(BeneficiaryService realService) {
        this.realService = realService;
    }

    @Override
    public void addBeneficiary(Beneficiary b) {
        requireStaff();
        realService.addBeneficiary(b);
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

    private static void requireStaff() {
        if (!Session.getInstance().managesAllRecords()) throw new IllegalArgumentException("Only staff can do this");
    }
}
