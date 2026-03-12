package Service;

import Finance.*;
import Account.BankAccount;
import Person.*;
import java.util.List;
import java.util.Scanner;

public class FinanceService {
    private List<Person> people;
    private List<BankAccount> accounts;
    private Scanner sc;

    public FinanceService(List<Person> people, List<BankAccount> accounts, Scanner sc) {
        this.people = people;
        this.accounts = accounts;
        this.sc = sc;
    }

    public void showFinanceMenu(User user) {
        int choice = 0;
        while (choice != 4) {
            System.out.println("\n--- PANEL DE INVERSIONES Y PRÉSTAMOS ---");
            System.out.println("1. Inversiones (Plazo Fijo, Indexados, Stocks)");
            System.out.println("2. Ver mis Inversiones Activas");
            System.out.println("3. Solicitar Préstamo (TAE 5.3% - 14%)");
            System.out.println("4. Volver");
            System.out.print("Selección: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt(); sc.nextLine();
                switch (choice) {
                    case 1 -> simulateAndInvest(user);
                    case 2 -> showUserInvestments(user);
                    case 3 -> manageLoan(user);
                    case 4 -> System.out.println("Saliendo...");
                }
            }
        }
    }

    private void simulateAndInvest(User user) {
        if (user.getBankAccounts().isEmpty()) {
            System.out.println("No tienes cuentas.");
            return;
        }

        System.out.println("\n--- PRODUCTOS ---");
        System.out.println("1. Plazo Fijo (4%) | 2. Indexado (7%) | 3. Acciones (12%)");
        int typeInt = sc.nextInt();
        System.out.print("Capital a invertir: ");
        double capital = sc.nextDouble();
        System.out.print("Años de proyección: ");
        int years = sc.nextInt();

        Investment.Type type = switch(typeInt) {
            case 2 -> Investment.Type.INDEX_FUND;
            case 3 -> Investment.Type.STOCKS;
            default -> Investment.Type.FIXED_TERM;
        };

        Investment inv = new Investment(type, capital, years);
        System.out.println("\n[SIMULACIÓN]: " + inv);

        // Lógica de compra real
        BankAccount acc = user.getBankAccounts().get(0);
        if (acc.getBalance() >= capital) {
            System.out.print("¿Confirmar inversión real? (s/n): ");
            if (sc.next().equalsIgnoreCase("s")) {
                acc.withdraw(capital);
                acc.getInvestments().add(inv); // Lo guardamos en la cuenta
                acc.addMovement("INVESTMENT", -capital, "Compra " + type.name, "");
                System.out.println("Inversión realizada.");
            }
        } else {
            System.out.println("Saldo insuficiente.");
        }
    }

    private void showUserInvestments(User user) {
        System.out.println("\n--- TUS INVERSIONES ---");
        user.getBankAccounts().forEach(acc -> {
            acc.getInvestments().forEach(inv -> System.out.println("- " + inv));
        });
    }

    private void manageLoan(User user) {
        System.out.print("Monto del préstamo: ");
        double amount = sc.nextDouble();
        // Propuesta: El TAE baja si pides más (economía de escala)
        double apr = (amount > 10000) ? 6.5 : 12.0;

        Loan loan = new Loan(amount, apr, 24); // 24 meses por defecto
        System.out.println("[OFERTA]: " + loan);
        System.out.print("¿Aceptar? (s/n): ");
        if (sc.next().equalsIgnoreCase("s")) {
            user.getBankAccounts().get(0).deposit(amount);
            user.getBankAccounts().get(0).addMovement("LOAN_ENTRY", amount, "Abono préstamo", "");
            System.out.println("Dinero ingresado.");
        }
    }
}

