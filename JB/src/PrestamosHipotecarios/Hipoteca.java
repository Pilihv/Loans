package PrestamosHipotecarios;

import Person.User;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clase abstracta que representa una hipoteca genérica.
 * Contiene los atributos comunes y métodos para calcular cuota e intereses.
 *
 * @author JavaBank
 * @version 1.0
 */
public abstract class Hipoteca implements Serializable {
    protected User cliente;               // Cliente titular
    protected LocalDate fechaInicio;       // Fecha de inicio del préstamo
    protected LocalDate fechaFin;          // Fecha de vencimiento
    protected int plazoAnios;               // 20, 30 o 40 años
    protected double capitalPrestado;       // Cantidad prestada
    protected double interesNominalAnual;   // Interés nominal anual actual (para el primer período)

    /**
     * Constructor de Hipoteca.
     * @param cliente Cliente que contrata
     * @param capital Importe del préstamo
     * @param plazoAnios Plazo en años (20,30,40)
     * @param interesNominalAnual Interés nominal anual (en %)
     */
    public Hipoteca(User cliente, double capital, int plazoAnios, double interesNominalAnual) {
        this.cliente = cliente;
        this.capitalPrestado = capital;
        this.plazoAnios = plazoAnios;
        this.interesNominalAnual = interesNominalAnual;
        this.fechaInicio = LocalDate.now();
        this.fechaFin = fechaInicio.plusYears(plazoAnios);
    }

    /**
     * Calcula la cuota mensual constante mediante el sistema de amortización francés.
     * @return Cuota mensual del primer mes, redondeada a dos decimales
     */
    public double calcularCuotaMensual() {
        double i = interesNominalAnual / 12.0 / 100.0; // interés mensual efectivo
        int n = plazoAnios * 12;                        // número de meses
        double cuota = capitalPrestado * i * Math.pow(1 + i, n) / (Math.pow(1 + i, n) - 1);
        return Math.round(cuota * 100.0) / 100.0;
    }

    /**
     * Calcula los intereses correspondientes al primer mes.
     * @return Intereses del primer mes
     */
    public double calcularInteresPrimerMes() {
        double i = interesNominalAnual / 12.0 / 100.0;
        return Math.round(capitalPrestado * i * 100.0) / 100.0;
    }

    /**
     * Obtiene las exigencias según el plazo total de la hipoteca.
     * @return Exigencias requeridas
     */
    public Exigencias getExigencias() {
        switch (plazoAnios) {
            case 20: return new Exigencias(true, 3);
            case 30: return new Exigencias(true, 2);
            case 40: return new Exigencias(true, 1);
            default: throw new IllegalArgumentException("Plazo no contemplado: " + plazoAnios);
        }
    }

    /**
     * Verifica si el cliente cumple con las exigencias de la hipoteca.
     * @param tieneNomina true si el cliente tiene nómina domiciliada
     * @param numSeguros número de seguros activos que tiene contratados
     * @return true si cumple, false en caso contrario
     */
    public boolean clienteCumpleExigencias(boolean tieneNomina, int numSeguros) {
        Exigencias ex = getExigencias();
        if (ex.isRequiereNomina() && !tieneNomina) return false;
        return numSeguros >= ex.getNumeroSegurosRequeridos();
    }

    // Getters
    public User getCliente() { return cliente; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public int getPlazoAnios() { return plazoAnios; }
    public double getInteresNominalAnual() { return interesNominalAnual; }
    public abstract String getTipo();

    @Override
    public String toString() {
        return String.format("%s [%d años] - Interés anual: %.2f%% - Cuota: %.2f € - Interés 1er mes: %.2f € - %s",
                getTipo(), plazoAnios, interesNominalAnual, calcularCuotaMensual(),
                calcularInteresPrimerMes(), getExigencias());
    }
}