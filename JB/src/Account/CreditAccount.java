package Account;

import Person.User;

import java.io.Serializable;
import java.util.InputMismatchException;
import java.util.Scanner;
/**
 * Clase abstracta que representa una cuenta de crédito genérica.
 * Proporciona atributos comunes como límite de crédito y porcentaje,
 * pero delega las operaciones concretas a las subclases.
 *
 * @author Scrum5
 * @version 4.1
 */
public abstract class CreditAccount extends BankAccount implements Serializable {
    protected double creditLimit = 0.0; // Límite de crédito (máximo descubierto permitido)
    protected double creditPercentage = 0.0; // Porcentaje de interés (no usado actualmente)

    public CreditAccount(String entity, String office, String accNumber, String dc, String IBAN,
                         String accountAlias, double creditLimit, double creditPercentage) {
        super(entity, office, accNumber, dc, IBAN, accountAlias);
        this.creditLimit = creditLimit;
        this.creditPercentage = creditPercentage;
    }

    // Getter para creditLimit
    public double getCreditLimit() {
        return creditLimit;
    }
}