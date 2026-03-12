package PrestamosHipotecarios;

import Person.User;

/**
 * Hipoteca a tipo variable: interés = Euríbor (2,23%) + diferencial (0,7%) = 2,93%.
 * Válida para cualquier plazo (20, 30, 40 años).
 *
 * @author JavaBank
 * @version 1.0
 */
public class HipotecaVariable extends Hipoteca {
    public static final double EURIBOR = 2.23;      // Valor actual del Euríbor
    public static final double DIFERENCIAL = 0.7;   // Diferencial fijo

    /**
     * Constructor de hipoteca variable.
     * @param cliente Cliente titular
     * @param capital Importe del préstamo
     * @param plazoAnios 20, 30 o 40 años
     */
    public HipotecaVariable(User cliente, double capital, int plazoAnios) {
        super(cliente, capital, plazoAnios, EURIBOR + DIFERENCIAL);
    }

    @Override
    public String getTipo() {
        return "Hipoteca Variable (Euríbor+" + DIFERENCIAL + "%)";
    }
}

