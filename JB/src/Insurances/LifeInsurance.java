package Insurances;

import Person.Person;

/**
 * Seguro de Vida.
 */
public class LifeInsurance extends Insurance {
    private double insuredCapital;
    private boolean includesDisability;
    private boolean includesCriticalIllness;
    private int age;
    private HealthCondition healthCondition;

    /**
     * Enum para clasificar el estado de salud.
     */
    public enum HealthCondition {
        EXCELLENT("Excelente", 0.8),
        GOOD("Buena", 1.0),
        FAIR("Regular", 1.3),
        POOR("Mala", 1.8);

        private final String description;
        private final double riskFactor;

        HealthCondition(String description, double riskFactor) {
            this.description = description;
            this.riskFactor = riskFactor;
        }

        public double getRiskFactor() { return riskFactor; }
        public String getDescription() { return description; }
    }

    /**
     * Constructor para seguro de vida.
     */
    public LifeInsurance(Person policyHolder, CoverageLevel coverageLevel,
                         double insuredCapital, HealthCondition healthCondition) {
        super(policyHolder, coverageLevel);

        // Asignar TODAS las variables primero
        this.insuredCapital = insuredCapital;
        this.healthCondition = healthCondition;
        this.age = calculateAge(policyHolder);
        this.includesDisability = coverageLevel == CoverageLevel.PREMIUM;
        this.includesCriticalIllness = coverageLevel == CoverageLevel.COMPREHENSIVE;

        calculatePremium();
    }

    @Override
    protected void calculatePremium() {
        double basePremium = 50.0;

        if (age < 35) {
            basePremium = 30;
        } else if (age <= 50) {
            basePremium = 120;
        } else {
            basePremium = 200 + (age - 50) * 10;
        }

        double capitalFactor = 1.0 + (insuredCapital / 10000) * 0.05;
        double healthFactor = healthCondition.getRiskFactor();

        double coverageFactor = switch(coverageLevel) {
            case BASIC -> 1.0;
            case INTERMEDIATE -> 1.3;
            case PREMIUM -> 1.8;
            case COMPREHENSIVE -> 2.2;
        };

        this.annualPremium = basePremium * capitalFactor * healthFactor * coverageFactor;
        this.monthlyPremium = annualPremium / 12;
    }

    // Getters
    public double getInsuredCapital() { return insuredCapital; }
    public boolean includesDisability() { return includesDisability; }
    public boolean includesCriticalIllness() { return includesCriticalIllness; }
    public int getAge() { return age; }
    public HealthCondition getHealthCondition() { return healthCondition; }

    @Override
    public String toString() {
        return String.format("%s - Edad: %d - Capital: EUR%.2f - Salud: %s",
                super.toString(), age, insuredCapital, healthCondition.getDescription());
    }
}
