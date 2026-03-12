package Insurances;

import Person.Person;

/**
 * Seguro de Hogar.
 * Cubre la vivienda y su contenido contra daños, robos, incendios, etc.
 * La prima varía según el tamaño, ubicación y valor de la propiedad.
 */
public class HomeInsurance extends Insurance {
    private double propertyValue;
    private double contentValue;
    private double squareMeters;
    private String address;
    private String city;
    private boolean hasSecuritySystem;
    private boolean includesElectricalDamage;
    private boolean includesWeatherEvents;

    /**
     * Constructor para seguro de hogar.
     * @param policyHolder Titular del seguro
     * @param coverageLevel Nivel de cobertura
     * @param propertyValue Valor de la vivienda
     * @param contentValue Valor del contenido
     * @param squareMeters Metros cuadrados de la vivienda
     * @param address Dirección de la vivienda
     * @param city Ciudad donde se ubica
     */
    public HomeInsurance(Person policyHolder, CoverageLevel coverageLevel,
                         double propertyValue, double contentValue, double squareMeters,
                         String address, String city) {
        super(policyHolder, coverageLevel);
        this.propertyValue = propertyValue;
        this.contentValue = contentValue;
        this.squareMeters = squareMeters;
        this.address = address;
        this.city = city;
        this.hasSecuritySystem = false;
        calculatePremium();
    }

    @Override
    protected void calculatePremium() {
        double basePremium = 150.0; // Base anual

        // Ajuste por valor de la propiedad (cada 50,000€ incrementa un 10%)
        double propertyFactor = 1.0 + (propertyValue / 50000) * 0.10;

        // Ajuste por tamaño
        double sizeFactor = 1.0 + (squareMeters / 50) * 0.15;

        // Ajuste por ubicación (simplificado - ciudades grandes más caras)
        double locationFactor = switch(city.toLowerCase()) {
            case "madrid", "barcelona", "valencia", "sevilla" -> 1.25;
            case "bilbao", "malaga", "zaragoza" -> 1.15;
            default -> 1.0;
        };

        // Descuento por sistema de seguridad
        double securityDiscount = hasSecuritySystem ? 0.90 : 1.0;

        // Ajuste por nivel de cobertura
        double coverageFactor = switch(coverageLevel) {
            case BASIC -> 1.0; // Solo edificio
            case INTERMEDIATE -> 1.5; // Edificio + contenido básico
            case PREMIUM -> 2.0; // Edificio + contenido completo + daños eléctricos
            case COMPREHENSIVE -> 2.5; // Todo incluido + eventos climáticos
        };

        this.annualPremium = basePremium * propertyFactor * sizeFactor *
                locationFactor * coverageFactor * securityDiscount;

        // Configurar coberturas adicionales según nivel
        this.includesElectricalDamage = coverageLevel.ordinal() >= CoverageLevel.PREMIUM.ordinal();
        this.includesWeatherEvents = coverageLevel == CoverageLevel.COMPREHENSIVE;

        this.monthlyPremium = annualPremium / 12;
    }

    /**
     * Añade sistema de seguridad para obtener descuento.
     * @param hasSystem true si tiene sistema de seguridad
     */
    public void setSecuritySystem(boolean hasSystem) {
        this.hasSecuritySystem = hasSystem;
        calculatePremium(); // Recalcula con el descuento
    }

    // Getters y setters específicos
    public double getPropertyValue() { return propertyValue; }
    public double getContentValue() { return contentValue; }
    public double getSquareMeters() { return squareMeters; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public boolean hasSecuritySystem() { return hasSecuritySystem; }
    public boolean includesElectricalDamage() { return includesElectricalDamage; }
    public boolean includesWeatherEvents() { return includesWeatherEvents; }

    @Override
    public String toString() {
        return String.format("%s - %s - %.0f m² - %s - Seguridad: %s",
                super.toString(), city, squareMeters, address,
                hasSecuritySystem ? "Sí" : "No");
    }
}

