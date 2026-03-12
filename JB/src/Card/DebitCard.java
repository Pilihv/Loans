package Card;

import Account.*;

import java.io.Serializable;

/**
 * Tarjeta de débito vinculada directamente a la cuenta.
 * Los pagos y retiros descuentan del saldo de la cuenta.
 * Tiene un límite diario de retiro.
 *
 * @author Scrum5
 * @version 4.1
 */
public class DebitCard extends Card implements Serializable {
    private static final long serialVersionUID = 1L;
    private double dailyWithdrawalLimit;    // Límite diario de retiro
    private double todayWithdrawn;          // Cantidad retirada hoy

    public DebitCard(BankAccount linkedAccount, String cardHolder) {
        super(linkedAccount, cardHolder, "DEBIT");
        this.dailyWithdrawalLimit = 600.0;
        this.todayWithdrawn = 0.0;
    }

    public DebitCard(BankAccount linkedAccount, String cardHolder, double dailyLimit) {
        super(linkedAccount, cardHolder, "DEBIT");
        this.dailyWithdrawalLimit = dailyLimit;
        this.todayWithdrawn = 0.0;
    }

    @Override
    public boolean makePayment(double amount, String description) {
        if (!active) {
            System.out.println("Tarjeta no activa.");
            return false;
        }

        if (amount <= 0) {
            System.out.println("Cantidad inválida.");
            return false;
        }

        if (linkedAccount.getBalance() >= amount) {
            linkedAccount.withdraw(amount);
            linkedAccount.addMovement("CARD_PAYMENT", -amount,
                    "Pago con tarjeta: " + description, "");
            System.out.println("Pago realizado: " + amount + "€");
            return true;
        } else {
            System.out.println("Fondos insuficientes en cuenta débito.");
            return false;
        }
    }

    @Override
    public boolean withdrawFromATM(double amount) {
        if (!active) {
            System.out.println("Tarjeta no activa.");
            return false;
        }

        if (amount <= 0) {
            System.out.println("Cantidad inválida.");
            return false;
        }

        if (todayWithdrawn + amount > dailyWithdrawalLimit) {
            System.out.println("Límite diario excedido. Límite: " +
                    dailyWithdrawalLimit + "€, Ya retirado: " +
                    todayWithdrawn + "€");
            return false;
        }

        if (linkedAccount.getBalance() >= amount) {
            linkedAccount.withdraw(amount);
            todayWithdrawn += amount;
            linkedAccount.addMovement("ATM_WITHDRAWAL", -amount,
                    "Retiro en cajero con tarjeta", "");
            System.out.println("Retirado " + amount + "€ del cajero.");
            return true;
        }
        System.out.println("Fondos insuficientes.");
        return false;
    }

    public void resetDailyLimit() {
        this.todayWithdrawn = 0.0;
    }

    public double getDailyWithdrawalLimit() { return dailyWithdrawalLimit; }
    public void setDailyWithdrawalLimit(double limit) {
        this.dailyWithdrawalLimit = limit;
    }
    public double getTodayWithdrawn() { return todayWithdrawn; }
}