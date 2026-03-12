package Card;
import Account.*;
import java.io.Serializable;

/**
 * Tarjeta de crédito con un límite de crédito y saldo pendiente.
 * Los pagos y retiros consumen el crédito disponible.
 *
 * @author Scrum5
 * @version 4.1
 */
public class CreditCard extends Card implements Serializable {
    private static final long serialVersionUID = 1L;
    private double creditLimit;       // Límite total de crédito
    private double availableCredit;   // Crédito disponible actual
    private double currentBalance;    // Saldo pendiente de pago

    public CreditCard(BankAccount linkedAccount, String cardHolder, double creditLimit) {
        super(linkedAccount, cardHolder, "CREDIT");
        this.creditLimit = creditLimit;
        this.availableCredit = creditLimit;
        this.currentBalance = 0.0;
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

        if (amount <= availableCredit) {
            currentBalance += amount;
            availableCredit -= amount;

            linkedAccount.setBalance(linkedAccount.getBalance() - amount);
            linkedAccount.addMovement("CREDIT_CARD_PAYMENT", -amount,
                    "Compra con tarjeta crédito: " + description, "");

            System.out.println("Compra con tarjeta de crédito: " + amount + "€");
            System.out.println("Crédito disponible: " + availableCredit + "€");
            return true;
        } else {
            System.out.println("Límite de crédito excedido.");
            System.out.println("Disponible: " + availableCredit + "€, Solicitado: " + amount + "€");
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

        double comission = amount * 0.04;   // Comisión del 4%
        double total = amount + comission;

        if (total <= availableCredit) {
            currentBalance += total;
            availableCredit -= total;

            linkedAccount.setBalance(linkedAccount.getBalance() - total);
            linkedAccount.addMovement("CREDIT_CARD_ATM", -total,
                    "Retiro cajero (comisión 4%): " + amount + "€", "");

            System.out.println("Retirado " + amount + "€ del cajero (comisión 4%: " +
                    comission + "€, total: " + total + "€)");
            System.out.println("Crédito disponible: " + availableCredit + "€");
            return true;
        } else {
            System.out.println("Límite de crédito insuficiente para el retiro + comisión.");
            return false;
        }
    }
    /**
     * Permite pagar parte del saldo pendiente de la tarjeta.
     * @param amount Cantidad a pagar.
     */
    public void makePaymentToCard(double amount) {
        if (amount > 0 && amount <= currentBalance) {
            currentBalance -= amount;
            availableCredit += amount;

            linkedAccount.setBalance(linkedAccount.getBalance() + amount);
            linkedAccount.addMovement("CREDIT_CARD_PAYMENT", amount,
                    "Pago tarjeta crédito", "");

            System.out.println("Pago a tarjeta de crédito: " + amount + "€");
            System.out.println("Saldo actual: " + currentBalance + "€");
            System.out.println("Crédito disponible: " + availableCredit + "€");
        }
    }
    // Getters
    public double getCreditLimit() { return creditLimit; }
    public double getAvailableCredit() { return availableCredit; }
    public double getCurrentBalance() { return currentBalance; }

    @Override
    public String toString() {
        return super.toString() +
                " | Límite: " + creditLimit + "€" +
                " | Disponible: " + availableCredit + "€" +
                " | Saldo: " + currentBalance + "€";
    }
}