package PrestamosHipotecarios;

import Person.User;

/**
 * Hipoteca a tipo fijo: interés constante durante todo el plazo.
 * Plazos: 20 años (2,1%), 30 años (3,1%), 40 años (4,0%).
 *
 * @author JavaBank
 * @version 1.0
 */
public class HipotecaFija extends Hipoteca {
    /**
     * Constructor de hipoteca fija.
     * @param cliente Cliente titular
     * @param capital Importe del préstamo
     * @param plazoAnios 20, 30 o 40 años
     * @throws IllegalArgumentException si el plazo no es válido
     */
    public HipotecaFija(User cliente, double capital, int plazoAnios) {
        super(cliente, capital, plazoAnios, obtenerInteresSegunPlazo(plazoAnios));
    }

    private static double obtenerInteresSegunPlazo(int plazo) {
        switch (plazo) {
            case 20: return 2.1;
            case 30: return 3.1;
            case 40: return 4.0;
            default: throw new IllegalArgumentException("Plazo no válido para hipoteca fija: " + plazo);
        }
    }

    @Override
    public String getTipo() {
        return "Hipoteca Fija";
    }
}

