package com.sanad.model.beneficiary;

import com.sanad.db.DatabaseConnection;

/**
 * PROXY PATTERN (Real Subject): changes beneficiaries and distributions in the database.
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

    private static BeneficiaryRepository beneficiaries() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(BeneficiaryRepository.class);
    }

    private static DistributionRepository distributions() {
        return DatabaseConnection.getInstance().getJdbi().onDemand(DistributionRepository.class);
    }
}
