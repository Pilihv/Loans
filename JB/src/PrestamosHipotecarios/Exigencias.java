package PrestamosHipotecarios;

import java.io.Serializable;

/**
 * Representa las exigencias que debe cumplir un cliente para contratar una hipoteca:
 * domiciliación de nómina y número mínimo de seguros.
 *
 * @author JavaBank
 * @version 1.0
 */
public class Exigencias implements Serializable {
    private boolean requiereNomina;      // true si es obligatorio tener nómina domiciliada
    private int numeroSegurosRequeridos; // mínimo de seguros exigidos

    /**
     * Constructor de Exigencias.
     * @param requiereNomina true si se exige nómina
     * @param numeroSegurosRequeridos número mínimo de seguros
     */
    public Exigencias(boolean requiereNomina, int numeroSegurosRequeridos) {
        this.requiereNomina = requiereNomina;
        this.numeroSegurosRequeridos = numeroSegurosRequeridos;
    }

    public boolean isRequiereNomina() { return requiereNomina; }
    public int getNumeroSegurosRequeridos() { return numeroSegurosRequeridos; }

    @Override
    public String toString() {
        return "Exigencias: nómina = " + (requiereNomina ? " obligatoria " : " no requerida ") +
                ", seguros mínimo = " + numeroSegurosRequeridos;
    }
}

