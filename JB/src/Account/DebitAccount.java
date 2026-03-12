package Account;

import java.io.Serializable;
/**
 * Clase abstracta que representa una cuenta de débito genérica.
 * No añade nuevos atributos, pero sirve como base para cuentas de débito concretas.
 *
 * @author Scrum5
 * @version 4.1
 */
public abstract class DebitAccount extends BankAccount implements Serializable {

    public DebitAccount(String entity, String office, String accNumber, String dc, String IBAN, String accountAlias) {
        super(entity, office, accNumber, dc, IBAN, accountAlias);
    }

    public DebitAccount(String entity, String office, String accNumber, String dc, String IBAN) {
        super(entity, office, accNumber, dc, IBAN);
    }
}

