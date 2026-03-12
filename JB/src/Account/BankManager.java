package Account;

import Person.*;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Clase que centraliza la creación de cuentas con control de permisos.
 * @author Scrum5
 * @version 4.0
 */
public class BankManager {
    private List<Person> people;
    private List<BankAccount> accounts;
    private Scanner sc;
    /**
     * Constructor que recibe las dependencias necesarias.
     * @param people Lista de personas del sistema
     * @param accounts Lista de cuentas del sistema
     * @param sc Scanner para entrada de usuario
     */
    public BankManager(List<Person> people, List<BankAccount> accounts, Scanner sc) {
        this.people = people;
        this.accounts = accounts;
        this.sc = sc;
    }


    /**
     * Crea una nueva cuenta bancaria para un cliente existente.
     * Permite elegir entre cuenta de débito o crédito.
     */
    public void createAccountForUser(Person ejecutor) {
        // Filtra solo usuarios (clientes) de la lista de personas
        List<User> clients = people.stream()
                .filter(p -> p instanceof User)  // Solo clientes
                .map(p -> (User) p)  // Cast a User
                .collect(Collectors.toList());

        // Verifica si hay clientes registrados
        if (clients.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return;
        }

        // Muestra lista de clientes disponibles
        System.out.println("\n--- SELECCIONE CLIENTE ---");
        for (int i = 0; i < clients.size(); i++) {
            System.out.println((i + 1) + ". " + clients.get(i).name);
        }
        System.out.print("Seleccione cliente: ");
        int idx = sc.nextInt() - 1;
        sc.nextLine();

        // Validación de entrada
        if (idx < 0 || idx >= clients.size()) {
            System.out.println("Cliente no válido.");
            return;
        }
        User client = clients.get(idx);

        // Datos de la nueva cuenta
        System.out.print("Alias para la cuenta: ");
        String alias = sc.nextLine();

        System.out.print("Tipo de cuenta (1: Débito / 2: Crédito Dreams): ");
        int tipo = sc.nextInt();
        sc.nextLine();
        int nivel = 1;
        if (tipo == 2) {
            System.out.print("Nivel (1:500, 2:1000, 3:5000): ");
            nivel = sc.nextInt();
            sc.nextLine();
        }
        // Crear la cuenta y asociarla
        BankAccount nueva = crearCuenta(client, alias, tipo, nivel);
        System.out.println("Cuenta creada exitosamente: " + nueva.IBAN);
    }
    /**
     * Método privado que construye la cuenta, la añade al cliente y a la lista global.
     * @return La cuenta creada.
     */
    private BankAccount crearCuenta(User cliente, String alias, int tipo, int nivel) {
        String accNum = String.format("%010d", getNextAccountNumber());
        String dc = BankAccount.calcDC("9999", "8888", accNum);
        String iban = BankAccount.calcIBAN("9999", "8888", accNum);

        BankAccount newAcc;
        if (tipo == 2) {
            newAcc = new StandardCreditAccount("9999", "8888", accNum, dc, iban, alias, nivel);
        } else {
            newAcc = new StandardDebitAccount("9999", "8888", accNum, dc, iban, alias);
        }

        cliente.getBankAccounts().add(newAcc);
        accounts.add(newAcc);
        return newAcc;
    }

    /**
     * Genera el próximo número de cuenta único.
     *
     * @return Siguiente número de cuenta disponible
     */
    private long getNextAccountNumber() {
        long max = 0;
        for (BankAccount a : accounts) {
            long n = Long.parseLong(a.accNumber);
            if (n > max) max = n;
        }
        return max + 1;
    }

}

