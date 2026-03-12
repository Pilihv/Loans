package Card;
import Account.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Clase abstracta que representa una tarjeta bancaria (débito o crédito).
 * Contiene los datos comunes y métodos para gestión de estado.
 *
 * @author Scrum5
 * @version 4.1
 */
public abstract class Card implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String cardNumber;  // Número de tarjeta (con espacios)
    protected LocalDate expirationDate;  // Fecha de caducidad
    protected String cvv;  // Código de seguridad
    protected String cardHolder;  // Nombre del titular
    protected BankAccount linkedAccount;  // Cuenta asociada
    protected boolean active;  // Estado (activa/inactiva)
    protected String cardType;  // Tipo: "DEBIT" o "CREDIT"

    public Card(BankAccount linkedAccount, String cardHolder, String cardType) {
        this.linkedAccount = linkedAccount;
        this.cardHolder = cardHolder;
        this.cardType = cardType;
        this.active = true;
        generateCardDetails();
    }
    /**
     * Genera número de tarjeta aleatorio, fecha de caducidad (3 años) y CVV.
     */
    private void generateCardDetails() {
        Random rand = new Random();
        StringBuilder cardNum = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) {
                cardNum.append(" ");
            }
            cardNum.append(rand.nextInt(10));
        }
        this.cardNumber = cardNum.toString();

        this.expirationDate = LocalDate.now().plusYears(3);

        this.cvv = String.format("%03d", rand.nextInt(1000));
    }
    // Métodos abstractos que cada tipo de tarjeta implementa
    public abstract boolean makePayment(double amount, String description);
    public abstract boolean withdrawFromATM(double amount);

    public String getFormattedExpirationDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
        return expirationDate.format(formatter);
    }

    public void activate() {
        this.active = true;
        System.out.println("Tarjeta activada: " + getMaskedCardNumber());
    }

    public void deactivate() {
        this.active = false;
        System.out.println("Tarjeta desactivada: " + getMaskedCardNumber());
    }

    public String getMaskedCardNumber() {
        String[] parts = cardNumber.split(" ");
        if (parts.length == 4) {
            return "**** **** **** " + parts[3];
        }
        return cardNumber;
    }
    // Getters y setters
    public String getCardNumber() { return cardNumber; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public String getCvv() { return cvv; }
    public String getCardHolder() { return cardHolder; }
    public BankAccount getLinkedAccount() { return linkedAccount; }
    public boolean isActive() { return active; }
    public String getCardType() { return cardType; }

    /**
     * Cambia el estado de activación de la tarjeta.
     * @param active true para activar, false para desactivar.
     */
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return cardType + " Card: " + getMaskedCardNumber() +
                " | Exp: " + getFormattedExpirationDate() +
                " | Linked to: " + linkedAccount.accountAlias;
    }
}