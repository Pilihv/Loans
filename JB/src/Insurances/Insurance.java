package Insurances;

import Person.*;
import PrestamosHipotecarios.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * Clase abstracta base para todos los tipos de seguros del banco.
 */
public abstract class Insurance implements Serializable {
    protected String policyNumber;
    protected Person policyHolder;
    protected LocalDate startDate;
    protected LocalDate endDate;
    protected double monthlyPremium;
    protected double annualPremium;
    protected boolean isActive;
    protected CoverageLevel coverageLevel;
    protected User cliente;
    protected Hipoteca hipoteca;
    /**
     * Enum que define los niveles de cobertura disponibles.
     */
    public enum CoverageLevel {
        BASIC("Básico"),
        INTERMEDIATE("Intermedio"),
        PREMIUM("Premium"),
        COMPREHENSIVE("Completo");

        private final String description;

        CoverageLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Constructor para crear un nuevo seguro.
     * @param policyHolder Titular del seguro
     * @param coverageLevel Nivel de cobertura seleccionado
     */
    public Insurance(Person policyHolder, CoverageLevel coverageLevel) {
        this.policyNumber = generatePolicyNumber();
        this.policyHolder = policyHolder;
        this.startDate = LocalDate.now();
        this.endDate = startDate.plusYears(1);
        this.coverageLevel = coverageLevel;
        this.isActive = true;
    }

    /**
     * Genera un número de póliza único.
     */
    private String generatePolicyNumber() {
        return "POL-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }

    /**
     * Método abstracto para calcular la prima del seguro.
     */
    protected abstract void calculatePremium();

    /**
     * Calcula la edad de una persona.
     * @param person Persona a evaluar
     * @return Edad en años
     */
    protected int calculateAge(Person person) {
        return Period.between(person.getBirthDate(), LocalDate.now()).getYears();
    }

    /**
     * Renueva la póliza por un año adicional.
     */
    public void renew() {
        if (isActive) {
            this.startDate = LocalDate.now();
            this.endDate = startDate.plusYears(1);
            calculatePremium();
        }
    }

    /**
     * Cancela la póliza de seguro.
     */
    public void cancel() {
        this.isActive = false;
    }

    // Getters
    public String getPolicyNumber() { return policyNumber; }
    public Person getPolicyHolder() { return policyHolder; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getMonthlyPremium() { return monthlyPremium; }
    public double getAnnualPremium() { return annualPremium; }
    public boolean isActive() { return isActive; }
    public CoverageLevel getCoverageLevel() { return coverageLevel; }
    public void setCliente(User cliente) { this.cliente = cliente; }
    public void setHipoteca(Hipoteca hipoteca) { this. hipoteca = hipoteca; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return String.format("%s - %s - Prima anual: EUR%.2f - Estado: %s",
                policyNumber, getClass().getSimpleName(), annualPremium,
                isActive ? "Activo" : "Cancelado");
    }
}