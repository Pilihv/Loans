package Insurances;

import Person.Person;
import java.util.ArrayList;
import java.util.List;

/**
 * Seguro de Salud.
 */
public class HealthInsurance extends Insurance {
    private int numberOfBeneficiaries;
    private List<String> beneficiaryNames;
    private boolean includesDental;
    private boolean includesHospitalization;
    private boolean includesSpecialists;
    private boolean includesEmergency;
    private boolean internationalCoverage;
    private double copaymentAmount;

    /**
     * Constructor para seguro de salud individual.
     */
    public HealthInsurance(Person policyHolder, CoverageLevel coverageLevel) {
        super(policyHolder, coverageLevel);
        this.numberOfBeneficiaries = 1;
        this.beneficiaryNames = new ArrayList<>();
        this.beneficiaryNames.add(policyHolder.getName());
        configureCoverage();
        calculatePremium();
    }

    /**
     * Constructor para seguro de salud familiar.
     */
    public HealthInsurance(Person policyHolder, CoverageLevel coverageLevel,
                           List<String> beneficiaryNames) {
        super(policyHolder, coverageLevel);
        this.numberOfBeneficiaries = beneficiaryNames.size() + 1;
        this.beneficiaryNames = new ArrayList<>(beneficiaryNames);
        this.beneficiaryNames.add(policyHolder.getName());
        configureCoverage();
        calculatePremium();
    }

    private void configureCoverage() {
        switch(coverageLevel) {
            case BASIC:
                this.includesDental = false;
                this.includesHospitalization = true;
                this.includesSpecialists = false;
                this.includesEmergency = true;
                this.internationalCoverage = false;
                this.copaymentAmount = 15.0;
                break;
            case INTERMEDIATE:
                this.includesDental = false;
                this.includesHospitalization = true;
                this.includesSpecialists = true;
                this.includesEmergency = true;
                this.internationalCoverage = false;
                this.copaymentAmount = 10.0;
                break;
            case PREMIUM:
                this.includesDental = true;
                this.includesHospitalization = true;
                this.includesSpecialists = true;
                this.includesEmergency = true;
                this.internationalCoverage = false;
                this.copaymentAmount = 5.0;
                break;
            case COMPREHENSIVE:
                this.includesDental = true;
                this.includesHospitalization = true;
                this.includesSpecialists = true;
                this.includesEmergency = true;
                this.internationalCoverage = true;
                this.copaymentAmount = 0.0;
                break;
        }
    }

    @Override
    protected void calculatePremium() {
        double baseMonthly = 40.0;
        int holderAge = calculateAge(policyHolder);

        double ageFactor;
        if (holderAge < 35) {
            ageFactor = 1.0;
        } else if (holderAge <= 50) {
            ageFactor = 1.3;
        } else if (holderAge <= 65) {
            ageFactor = 1.7;
        } else {
            ageFactor = 2.2;
        }

        double familyFactor;
        if (numberOfBeneficiaries == 1) {
            familyFactor = 1.0;
        } else if (numberOfBeneficiaries == 2) {
            familyFactor = 1.8;
        } else if (numberOfBeneficiaries == 3) {
            familyFactor = 2.4;
        } else {
            familyFactor = 2.4 + (numberOfBeneficiaries - 3) * 0.5;
        }

        double coverageFactor = switch(coverageLevel) {
            case BASIC -> 1.0;
            case INTERMEDIATE -> 1.5;
            case PREMIUM -> 2.0;
            case COMPREHENSIVE -> 2.8;
        };

        double copaymentFactor = 1.0 + (15.0 - copaymentAmount) / 100;
        double internationalFactor = internationalCoverage ? 1.4 : 1.0;
        double dentalFactor = includesDental ? 1.2 : 1.0;

        this.monthlyPremium = baseMonthly * ageFactor * familyFactor *
                coverageFactor * copaymentFactor *
                internationalFactor * dentalFactor;

        this.annualPremium = monthlyPremium * 12;
    }

    // Getters
    public int getNumberOfBeneficiaries() {
        return numberOfBeneficiaries;
    }

    public List<String> getBeneficiaryNames() {
        return new ArrayList<>(beneficiaryNames);
    }

    public boolean includesDental() {
        return this.includesDental;
    }

    public boolean includesHospitalization() {
        return this.includesHospitalization;
    }

    public boolean includesSpecialists() {
        return this.includesSpecialists;
    }

    public boolean includesEmergency() {
        return this.includesEmergency;
    }

    public boolean hasInternationalCoverage() {
        return internationalCoverage;
    }

    public double getCopaymentAmount() {
        return copaymentAmount;
    }

    @Override
    public String toString() {
        return String.format("%s - Beneficiarios: %d - Dental: %s - Copago: EUR%.2f",
                super.toString(), numberOfBeneficiaries,
                includesDental ? "Si" : "No", copaymentAmount);
    }
}