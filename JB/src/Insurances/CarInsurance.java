package Insurances;

import Person.Person;

/**
 * Seguro de Automovil.
 * Cubre los riesgos asociados a la conduccion de vehiculos.
 * Ofrece diferentes niveles desde responsabilidad civil basica hasta cobertura completa.
 */
public class CarInsurance extends Insurance {
    private String licensePlate;
    private String brand;
    private String model;
    private int year;
    private double vehicleValue;
    private int driverAge;
    private int yearsLicensed;
    private boolean hasAccidents;
    private boolean hasDeductible;
    private double deductibleAmount;

    /**
     * Constructor para seguro de automovil.
     * @param policyHolder Titular del seguro
     * @param coverageLevel Nivel de cobertura
     * @param licensePlate Matricula del vehiculo
     * @param brand Marca del vehiculo
     * @param model Modelo del vehiculo
     * @param year Año de fabricacion
     * @param vehicleValue Valor del vehiculo
     */
    public CarInsurance(Person policyHolder, Insurance.CoverageLevel coverageLevel,
                        String licensePlate, String brand, String model,
                        int year, double vehicleValue) {
        super(policyHolder, coverageLevel);
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.vehicleValue = vehicleValue;
        this.driverAge = calculateAge(policyHolder);
        this.yearsLicensed = calculateYearsLicensed();
        this.hasAccidents = false;
        this.hasDeductible = coverageLevel != Insurance.CoverageLevel.COMPREHENSIVE;
        this.deductibleAmount = hasDeductible ? calculateDeductible() : 0;
        calculatePremium();
    }

    /**
     * Calcula los años que lleva el conductor con carnet.
     * @return Años de experiencia
     */
    private int calculateYearsLicensed() {
        // Simplificacion: asume que obtuvo el carnet a los 18 años
        return Math.max(0, driverAge - 18);
    }

    /**
     * Calcula el importe de la franquicia.
     * @return Importe de la franquicia
     */
    private double calculateDeductible() {
        return vehicleValue * 0.02; // 2% del valor del vehiculo
    }

    @Override
    protected void calculatePremium() {
        double basePremium = 160.0; // Base anual para terceros

        // Ajuste por edad del conductor
        double ageFactor;
        if (driverAge < 25) {
            ageFactor = 2.0; // Jovenes: mas riesgo
        } else if (driverAge <= 65) {
            ageFactor = 1.0; // Edad optima
        } else {
            ageFactor = 1.3; // Mayores: riesgo moderado
        }

        // Ajuste por experiencia
        double experienceFactor = yearsLicensed < 3 ? 1.5 : 1.0;

        // Ajuste por valor del vehiculo
        double valueFactor = 1.0 + (vehicleValue / 20000) * 0.15;

        // Ajuste por antiguedad
        int vehicleAge = java.time.Year.now().getValue() - year;
        double ageVehicleFactor = 1.0 - (vehicleAge * 0.02); // Deprecia 2% por año
        ageVehicleFactor = Math.max(0.7, Math.min(1.0, ageVehicleFactor));

        // Penalizacion por accidentes previos
        double accidentFactor = hasAccidents ? 1.25 : 1.0;

        // Ajuste por nivel de cobertura
        double coverageFactor = switch(coverageLevel) {
            case BASIC -> 1.0; // Terceros basico
            case INTERMEDIATE -> 1.5; // Terceros ampliado
            case PREMIUM -> 2.2; // Todo riesgo con franquicia
            case COMPREHENSIVE -> 3.5; // Todo riesgo sin franquicia
        };

        // Factor de descuento por franquicia
        double deductibleFactor = hasDeductible ? 0.85 : 1.0;

        this.annualPremium = basePremium * ageFactor * experienceFactor *
                valueFactor * ageVehicleFactor * accidentFactor *
                coverageFactor * deductibleFactor;

        this.monthlyPremium = annualPremium / 12;
    }

    /**
     * Registra un accidente para ajustar la prima futura.
     */
    public void registerAccident() {
        this.hasAccidents = true;
        calculatePremium(); // Recalcula con el recargo
    }

    // Getters especificos
    public String getLicensePlate() { return licensePlate; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public double getVehicleValue() { return vehicleValue; }
    public int getDriverAge() { return driverAge; }
    public int getYearsLicensed() { return yearsLicensed; }
    public boolean hasAccidents() { return hasAccidents; }
    public boolean hasDeductible() { return hasDeductible; }
    public double getDeductibleAmount() { return deductibleAmount; }

    @Override
    public String toString() {
        return String.format("%s - %s %s (%d) - Matricula: %s - Conductor: %d anios",
                super.toString(), brand, model, year, licensePlate, driverAge);
    }
}
