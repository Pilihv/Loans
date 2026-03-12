package Account;

import java.io.Serializable;

/**
 * Cuenta de débito estándar que permite operaciones solo si hay saldo disponible.
 * Sujeta a bloqueos por morosidad en otras cuentas del titular.
 *
 * @author Scrum5
 * @version 4.1
 */
public class StandardDebitAccount extends DebitAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private boolean blockedByDebt = false;

    public StandardDebitAccount(String entity, String office, String accNumber, String dc, String IBAN, String alias) {
        super(entity, office, accNumber, dc, IBAN, alias);
    }

    /**
     * Bloquea o desbloquea las salidas de capital de la cuenta.
     * @param blocked true para bloquear por deuda persistente.
     */
    public void setBlockedByDebt(boolean blocked) { this.blockedByDebt = blocked; }

    // ===== Implementación de métodos bancarios =====
    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            addMovement("DEPOSIT", amount, "Ingreso en efectivo", "");
        }
    }

    @Override
    public void withdraw(double amount) {
        if (blockedByDebt) {
            System.out.println("OPERACIÓN BLOQUEADA: Deuda persistente en su cuenta de crédito.");
            return;
        }
        if (amount > 0 && this.balance >= amount) {
            this.balance -= amount;
            addMovement("WITHDRAW", -amount, "Retirada de efectivo", "");
            return;
        } else {
            System.out.println("Saldo insuficiente.");
            return;
        }
    }

    @Override
    public void transfer(double amount, BankAccount targetAccount) {
        if (targetAccount == null) {
            System.out.println(" Error: Cuenta destino no válida.");
            return;
        }

        // Verificar que no sea la misma cuenta (doble verificación)
        if (this == targetAccount || this.IBAN.equals(targetAccount.getIBAN())) {
            System.out.println(" Error: No puedes transferir a la misma cuenta.");
            return;
        }

        if (amount <= 0) {
            System.out.println("✗ Error: El monto debe ser mayor a 0.");
            return;
        }

        if (blockedByDebt) {
            System.out.println(" Error: Cuenta bloqueada por deuda.");
            return;
        }

        if (this.balance >= amount) {
            // Restar de cuenta origen
            this.balance -= amount;

            // Sumar a cuenta destino
            targetAccount.setBalance(targetAccount.getBalance() + amount);

            // Registrar movimiento en cuenta origen
            addMovement("TRANSFER_OUT", -amount,
                    "Transferencia a: " + targetAccount.accountAlias,
                    targetAccount.getIBAN());

            // Registrar movimiento en cuenta destino
            targetAccount.addMovement("TRANSFER_IN", amount,
                    "Transferencia de: " + this.accountAlias,
                    this.IBAN);

            System.out.printf(" Transferencia de $%.2f realizada con éxito.%n", amount);
        } else {
            System.out.printf("✗ Saldo insuficiente. Necesitas: $%.2f | Tienes: $%.2f%n",
                    amount, this.balance);
        }
    }

    @Override
    public void rechargeSIM(double amount, String phoneNumber) { // MODIFICADO
        if (!blockedByDebt && this.balance >= amount) {
            this.balance -= amount;
            addMovement("SIM_RECHARGE", -amount,
                    "Recarga de móvil al número: " + phoneNumber, "");
            System.out.printf(" Recarga de $%.2f realizada al número: %s%n", amount, phoneNumber);
        } else {
            if (blockedByDebt) {
                System.out.println(" No se pudo realizar la recarga. Cuenta bloqueada por deuda.");
            } else {
                System.out.println(" No se pudo realizar la recarga. Saldo insuficiente.");
            }
        }
    }

    public boolean isBlockedByDebt() { return blockedByDebt;}
}