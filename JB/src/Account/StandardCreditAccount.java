package Account;

import java.io.Serializable;
/**
 * Representa una cuenta de crédito con límites basados en niveles (Sueños).
 * Permite disponer de capital hasta un límite mensual y gestiona los meses de deuda.
 * @author Scrum5
 * @version 2.0
 */
public class
StandardCreditAccount extends CreditAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private int creditLevel; // Nivel de crédito (1, 2, 3)
    private int monthsInDebt; // Meses consecutivos con saldo negativo
    private double debtAmount = 0.0; // Monto actual de deuda
    /**
     * Constructor para crear una cuenta de crédito basada en niveles.
     *
     * @param entity Entidad bancaria (9999)
     * @param office Oficina (8888)
     * @param accNumber Número de cuenta correlativo
     * @param dc Dígito de control
     * @param IBAN Código IBAN completo
     * @param alias Alias de la cuenta
     * @param level Nivel de crédito (1: 500, 2: 1000, 3: 5000)
     */
    public StandardCreditAccount(String entity, String office, String accNumber, String dc, String IBAN, String alias, int level) {
        // Llamamos al constructor de CreditAccount con el límite correspondiente al nivel
        super(entity, office, accNumber, dc, IBAN, alias, getLimitByLevel(level), 0.0);
        this.creditLevel = level;
        this.monthsInDebt = 0;
    }
    private static double getLimitByLevel(int level) {
        return switch (level) {
            case 1 -> 500.0;
            case 2 -> 1000.0;
            case 3 -> 5000.0;
            default -> 500.0;
        };
    }
    /**
     * @return El número de meses que la cuenta ha permanecido con saldo negativo.
     */
    public int getMonthsInDebt() { return monthsInDebt; }

    /**
     * Incrementa o resetea el contador de meses de deuda.
     * @param months Meses a establecer
     */
    public void setMonthsInDebt(int months) { this.monthsInDebt = months; }

    // ===== Implementación de métodos bancarios =====
    @Override
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            addMovement("CREDIT_DEPOSIT", amount, "Abono a cuenta de crédito", "");
            if (this.balance >= 0) monthsInDebt = 0; // Si salda la deuda, reseteamos
        }
    }

    @Override
    public void withdraw(double amount) {
        // Si tiene deuda de meses anteriores, no puede usar el crédito
        if (monthsInDebt >= 1) {
            System.out.println("CRÉDITO BLOQUEADO: Debe saldar la deuda del mes anterior.");
            return;
        }
        // El balance en crédito puede bajar hasta el -creditLimit
        if (this.balance - amount >= -this.creditLimit) {
            this.balance -= amount;
            addMovement("CREDIT_WITHDRAW", -amount, "Disposición de crédito", "");
        } else {
            System.out.println("Límite de crédito nivel " + creditLevel + " excedido.");
        }
    }
    @Override
    public void transfer(double amount, BankAccount targetAccount) {
        if (targetAccount == null) {
            System.out.println("✗ Error: Cuenta destino no válida.");
            return;
        }

        // Verificar que no sea la misma cuenta
        if (this == targetAccount || this.IBAN.equals(targetAccount.getIBAN())) {
            System.out.println("✗ Error: No puedes transferir a la misma cuenta.");
            return;
        }

        if (amount <= 0) {
            System.out.println("✗ Error: El monto debe ser mayor a 0.");
            return;
        }

        // Verificar límite de crédito
        if (this.balance - amount < -this.creditLimit) {
            System.out.printf("✗ Límite de crédito excedido.%n");
            System.out.printf("  Saldo actual: $%.2f | Límite: $%.2f%n",
                    this.balance, this.creditLimit);
            return;
        }

        // Realizar transferencia
        this.balance -= amount;
        targetAccount.setBalance(targetAccount.getBalance() + amount);

        // Registrar movimientos
        addMovement("TRANSFER_OUT", -amount,
                "Transferencia a: " + targetAccount.accountAlias,
                targetAccount.getIBAN());

        targetAccount.addMovement("TRANSFER_IN", amount,
                "Transferencia de: " + this.accountAlias,
                this.IBAN);

        System.out.printf("✓ Transferencia de $%.2f realizada con éxito.%n", amount);

        // Actualizar deuda si el balance es negativo
        if (this.balance < 0) {
            monthsInDebt++;
            debtAmount = Math.abs(this.balance);
        }
    }

    @Override
    public void rechargeSIM(double amount, String phoneNumber) { // MODIFICADO
        if (this.balance - amount >= -this.creditLimit) {
            this.balance -= amount;
            addMovement("SIM_RECHARGE", -amount,
                    "Recarga móvil con crédito al número: " + phoneNumber, "");
            System.out.printf("✓ Recarga de $%.2f realizada al número: %s%n", amount, phoneNumber);

            // Si el balance es negativo, incrementar meses en deuda
            if (this.balance < 0) {
                monthsInDebt++;
                debtAmount = Math.abs(this.balance);
            }
        } else {
            System.out.printf("✗ No se pudo realizar la recarga. Límite de crédito excedido.%n");
            System.out.printf("  Saldo actual: $%.2f | Límite: $%.2f%n",
                    this.balance, this.creditLimit);
        }
    }

    public double getCreditLimit() { return creditLimit;}
}