package com.sanad.model.beneficiary;

/**
 * PROXY PATTERN (Subject): the protected operations on beneficiaries.
 */
public interface BeneficiaryService {
    void addBeneficiary(Beneficiary b);

    void updateBeneficiary(Beneficiary b);

    void deleteBeneficiary(int id);

    void addDistribution(Distribution d);

    void updateDistribution(Distribution d);

    void deleteDistribution(int id);
}
