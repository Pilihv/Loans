package Service;
import Card.*;
import Account.*;
import Person.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Servicio para la gestión de tarjetas.
 */
public class CardService {
    private List<Person> people;
    private List<BankAccount> accounts;
    private Scanner sc;

    public CardService(List<Person> people, List<BankAccount> accounts, Scanner sc) {
        this.people = people;
        this.accounts = accounts;
        this.sc = sc;
    }

    /**
     * Menú de gestión de tarjetas del usuario.
     *
     * @param user Usuario que gestionará sus tarjetas
     */
    public void cardManagementMenu(User user) {
        int op = 0;
        while (op != 6) {
            System.out.println("\n--- GESTIÓN DE TARJETAS ---");
            System.out.println("1. Solicitar nueva tarjeta");
            System.out.println("2. Ver mis tarjetas");
            System.out.println("3. Activar/Desactivar tarjeta");
            System.out.println("4. Realizar pago con tarjeta");
            System.out.println("5. Retiro en cajero automático");
            System.out.println("6. Volver al menú principal");
            System.out.print("Su elección: ");

            if (sc.hasNextInt()) {
                op = sc.nextInt();
                sc.nextLine();
                switch (op) {
                    case 1 -> requestCard(user);
                    case 2 -> viewUserCards(user);
                    case 3 -> toggleCardStatus(user);
                    case 4 -> makeCardPayment(user);
                    case 5 -> atmWithdrawal(user);
                    case 6 -> System.out.println("Volviendo al menú principal...");
                    default -> System.out.println("Opción inválida.");
                }
            } else {
                System.out.println("Por favor ingrese un número.");
                sc.nextLine();
            }
        }
    }

    /**
     * Solicita una nueva tarjeta para una cuenta.
     *
     * @param user Usuario que solicita la tarjeta
     */
    public void requestCard(User user) {
        BankAccount acc = selectUserAccount(user, sc);
        if (acc == null) return;

        // Crea tarjeta según tipo de cuenta
        Card nc;
        if (acc instanceof CreditAccount) {
            // Tarjeta de crédito con límite del 50% del saldo
            nc = new CreditCard(acc, user.name, acc.getBalance() * 0.5);
        } else {
            // Tarjeta de débito normal
            nc = new DebitCard(acc, user.name);
        }
        acc.addCard(nc);
        System.out.println("Tarjeta emitida: " + nc.getMaskedCardNumber());
    }

    /**
     * Muestra todas las tarjetas del usuario.
     *
     * @param user Usuario cuyas tarjetas se mostrarán
     */
    public void viewUserCards(User user) {
        System.out.println("\n--- SUS TARJETAS ---");
        for (BankAccount acc : user.getBankAccounts()) {
            acc.showCards();
        }
    }

    /**
     * Activa o desactiva una tarjeta.
     *
     * @param u Usuario dueño de la tarjeta
     */
    public void toggleCardStatus(User u) {
        Card c = selectUserCard(u);
        if (c != null) {
            c.setActive(!c.isActive());
            System.out.println("Tarjeta " + (c.isActive() ? "activada" : "desactivada") + ".");
        }
    }

    /**
     * Realiza un pago con tarjeta.
     *
     * @param u Usuario que realiza el pago
     */
    public void makeCardPayment(User u) {
        Card c = selectUserCard(u);
        if (c != null && c.isActive()) {
            System.out.print("Monto del pago: ");
            double m = sc.nextDouble();
            sc.nextLine();
            System.out.print("Concepto del pago: ");
            String desc = sc.nextLine();

            if (c.makePayment(m, desc)) {
                System.out.println("Pago realizado exitosamente.");
            }
        } else if (c != null && !c.isActive()) {
            System.out.println("La tarjeta está desactivada. Active primero la tarjeta.");
        }
    }

    /**
     * Retira dinero de un cajero automático.
     *
     * @param u Usuario que realiza el retiro
     */
    public void atmWithdrawal(User u) {
        Card c = selectUserCard(u);
        if (c != null && c.isActive()) {
            System.out.print("Monto a retirar del cajero: ");
            double m = sc.nextDouble();
            sc.nextLine();

            if (c.withdrawFromATM(m)) {
                System.out.println("Retiro realizado exitosamente.");
            }
        }
    }

    /**
     * Permite al usuario seleccionar una de sus cuentas.
     *
     * @param user Usuario que seleccionará la cuenta
     * @return Cuenta seleccionada o null si no hay cuentas
     */
    private BankAccount selectUserAccount(User user, Scanner sc) {
        if (user.getBankAccounts().isEmpty()) {
            System.out.println("No tiene cuentas disponibles.");
            return null;
        }

        System.out.println("\n--- SUS CUENTAS ---");
        for (int i = 0; i < user.getBankAccounts().size(); i++) {
            System.out.println((i + 1) + ". " + user.getBankAccounts().get(i).accountAlias);
        }
        System.out.print("Seleccione cuenta (1-" + user.getBankAccounts().size() + "): ");

        int choice = sc.nextInt() - 1;
        sc.nextLine();

        return (choice >= 0 && choice < user.getBankAccounts().size()) ?
                user.getBankAccounts().get(choice) : null;
    }

    /**
     * Selecciona una tarjeta específica del usuario.
     *
     * @param user Usuario dueño de las tarjetas
     * @return Tarjeta seleccionada o null si no hay tarjetas
     */
    private Card selectUserCard(User user) {
        List<Card> cards = new ArrayList<>();

        // Recolecta todas las tarjetas del usuario
        user.getBankAccounts().forEach(a -> cards.addAll(a.getCards()));

        if (cards.isEmpty()) {
            System.out.println("No tiene tarjetas disponibles.");
            return null;
        }

        System.out.println("\n Seleccione tarjeta: ");
        for (int i = 0; i < cards.size(); i++) {
            System.out.println((i + 1) + ". " + cards.get(i).getMaskedCardNumber());
        }

        int c = sc.nextInt() - 1;
        sc.nextLine();
        return (c >= 0 && c < cards.size()) ? cards.get(c) : null;
    }
}
