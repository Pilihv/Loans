package PrestamosHipotecarios;

import Person.User;

/**
 * Hipoteca mixta: primeros años a tipo fijo, luego variable.
 * - 5 años fijos al 3% (tipoMixta = "5")
 * - 10 años fijos al 4% (tipoMixta = "10")
 * Plazos totales: 20, 30 o 40 años.
 *
 * @author JavaBank
 * @version 1.0
 */
public class HipotecaMixta extends Hipoteca {
    private int periodoFijoMeses;        // Duración del período fijo en meses
    private double interesFijo;           // Interés durante el período fijo
    private double interesVariable;       // Interés que se aplicará después (Euríbor + diferencial)

    /**
     * Constructor de hipoteca mixta.
     * @param cliente Cliente titular
     * @param capital Importe del préstamo
     * @param plazoAnios 20, 30 o 40 años
     * @param tipoMixta "5" para 5 años fijos al 3%, "10" para 10 años fijos al 4%
     * @throws IllegalArgumentException si el plazo no es válido o el tipoMixta es incorrecto
     */
    public HipotecaMixta(User cliente, double capital, int plazoAnios, String tipoMixta) {
        super(cliente, capital, plazoAnios, 0); // interés temporal, se fija después
        if (plazoAnios != 20 && plazoAnios != 30 && plazoAnios != 40) {
            throw new IllegalArgumentException("Plazo no válido para hipoteca mixta: " + plazoAnios);
        }
        this.interesVariable = HipotecaVariable.EURIBOR + HipotecaVariable.DIFERENCIAL;

        if ("5".equals(tipoMixta)) {
            if (plazoAnios < 5) throw new IllegalArgumentException("El plazo no puede ser menor que el período fijo");
            this.periodoFijoMeses = 5 * 12;
            this.interesFijo = 3.0;
        } else if ("10".equals(tipoMixta)) {
            if (plazoAnios < 10) throw new IllegalArgumentException("El plazo no puede ser menor que el período fijo");
            this.periodoFijoMeses = 10 * 12;
            this.interesFijo = 4.0;
        } else {
            throw new IllegalArgumentException("Tipo de mixta no válido: " + tipoMixta);
        }
        // El interés inicial es el fijo (para el primer período)
        this.interesNominalAnual = this.interesFijo;
    }

    /**
     * La cuota mensual durante el período fijo se calcula con el interés fijo y el plazo total.
     * @return cuota mensual constante durante los primeros años
     */
    @Override
    public double calcularCuotaMensual() {
        double i = interesFijo / 12.0 / 100.0;
        int n = plazoAnios * 12;
        double cuota = capitalPrestado * i * Math.pow(1 + i, n) / (Math.pow(1 + i, n) - 1);
        return Math.round(cuota * 100.0) / 100.0;
    }

    @Override
    public String getTipo() {
        return String.format("Hipoteca Mixta (%d años fijos al %.1f%%, luego variable)",
                periodoFijoMeses / 12, interesFijo);
    }
}