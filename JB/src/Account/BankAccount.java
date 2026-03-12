package Account;

import Person.*;
import Card.*;
import Finance.Investment;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Clase abstracta que representa una cuenta bancaria genérica.
 * Contiene atributos comunes y métodos para gestión de tarjetas y movimientos.
 *
 * @author Scrum5
 * @version 4.1
 */
public abstract class BankAccount implements Accounting, Serializable {
    private static final long serialVersionUID = 1L;

    public String entity = "9999", office = "8888";
    public String dc = "", accNumber = "";
    public String IBAN = "";
    public String accountAlias = "";
    public double balance = 0.0;

    public List<Card> cards = new ArrayList<>();
    protected transient Scanner sc = new Scanner(System.in);
    public List<Movement> movements = new ArrayList<>();
    private ArrayList<Investment> investments = new ArrayList<>();

    public ArrayList<Investment> getInvestments() {
        if (investments == null) investments = new ArrayList<>(); // Evita NullPointerException
        return investments;
    }
    /**
     * Constructor principal.
     */
    public BankAccount(String entity, String office, String accNumber, String dc, String IBAN, String accountAlias) {
        this.entity = entity;
        this.office = office;
        this.accNumber = accNumber;
        this.dc = dc;
        this.IBAN = IBAN;
        this.accountAlias = accountAlias;
        this.balance = 0.0;
    }
    /**
     * Constructor con alias por defecto.
     */
    public BankAccount(String entity, String office, String accNumber, String dc, String IBAN) {
        this(entity, office, accNumber, dc, IBAN, "Account " + accNumber);
    }

    // Métodos para tarjetas
    public void addCard(Card card) {
        cards.add(card);
        addMovement("CARD_ISSUED", 0.0, "Tarjeta emitida: " + card.getCardType(), "");
        System.out.println("Tarjeta añadida a la cuenta: " + accountAlias);
    }

    public List<Card> getCards() {
        return cards;
    }

    public boolean hasCards() {
        return !cards.isEmpty();
    }

    public void showCards() {
        if (cards.isEmpty()) {
            System.out.println("No hay tarjetas asociadas a esta cuenta.");
            return;
        }

        System.out.println("\n--- Tarjetas de la cuenta " + accountAlias + " ---");
        for (int i = 0; i < cards.size(); i++) {
            System.out.println((i + 1) + ". " + cards.get(i));
        }
    }
    // ===== Cálculo de DC e IBAN =====
    public static String calcDC(String entidad, String oficina, String cuenta) {
        String e = String.format("%04d", Integer.parseInt(entidad));
        String o = String.format("%04d", Integer.parseInt(oficina));
        String c = String.format("%010d", Long.parseLong(cuenta));

        int[] w1 = {4, 8, 5, 10, 9, 7, 3, 6};
        int[] w2 = {1, 2, 4, 8, 5, 10, 9, 7, 3, 6};

        String bloque1 = "00" + e + o;
        int suma1 = 0;
        for (int i = 0; i < 8; i++) suma1 += (bloque1.charAt(i) - '0') * w1[i];
        int d1 = 11 - (suma1 % 11);
        if (d1 == 11) d1 = 0; else if (d1 == 10) d1 = 1;

        int suma2 = 0;
        for (int i = 0; i < 10; i++) suma2 += (c.charAt(i) - '0') * w2[i];
        int d2 = 11 - (suma2 % 11);
        if (d2 == 11) d2 = 0; else if (d2 == 10) d2 = 1;

        return "" + d1 + d2;
    }

    public static String calcIBAN(String entity, String office, String accNumber) {
        String dc = calcDC(entity, office, accNumber);
        String bban = entity + office + dc + accNumber;
        String numeric = bban + "142800";

        BigInteger num = new BigInteger(numeric);
        int resto = num.mod(BigInteger.valueOf(97)).intValue();
        int cd = 98 - resto;
        return "ES" + String.format("%02d", cd) + bban;
    }
    /**
     * Permite al usuario cambiar el alias de la cuenta.
     * (Se usa desde la consola, aunque no es lo más recomendable en una arquitectura MVC)
     */
    public String changeAccountAlias() {
        if (sc == null) sc = new Scanner(System.in);
        System.out.println("Do you want to give an alias to your account? (yes/no)");
        String check = sc.nextLine();
        if (check.equalsIgnoreCase("yes") || check.equalsIgnoreCase("si")) {
            System.out.print("Introduce the new alias: ");
            this.accountAlias = sc.nextLine();
        }
        return this.accountAlias;
    }

    // MÉTODOS ABSTRACTOS - MODIFICAR rechargeSIM para incluir phoneNumber
    public abstract void deposit(double amount);
    public abstract void withdraw(double amount);
    public abstract void transfer(double amount, BankAccount targetAccount);
    public abstract void rechargeSIM(double amount, String phoneNumber); // MODIFICADO

    // ===== Gestión de movimientos =====
    public void addMovement(String type, double monto, String description, String targetAccount) {
        Movement movement = new Movement(type, monto, this.balance, description, targetAccount);
        movements.add(movement);
    }

    public void showMovementHistory() {
        if (movements.isEmpty()) {
            System.out.println("No movement history.");
            return;
        }
        System.out.println("\n**** Movements History: " + accountAlias + " (" + IBAN + ") ****");
        for (int i = movements.size() - 1; i >= 0; i--) {
            System.out.println(movements.get(i));
        }
    }
    // ===== Getters y setters =====
    public String getIBAN() { return IBAN; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public List<Movement> getMovements() { return movements; }

    @Override
    public String toString() {
        return String.format("Cuenta: %s - IBAN: %s - Saldo: $%.2f",
                accountAlias, IBAN, balance);
    }
}