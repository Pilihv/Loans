package Service;

import Account.*;
import Person.*;
import java.util.List;
import java.util.Scanner;

/**
 * Servicio que encapsula las operaciones con cuentas bancarias.
 * Todas las operaciones reciben los objetos necesarios desde AccessScreen.
 */
public class AccountService {
    private List<Person> people;
    private List<BankAccount> accounts;
    private Scanner sc;

    public AccountService(List<Person> people, List<BankAccount> accounts, Scanner sc) {
        this.people = people;
        this.accounts = accounts;
        this.sc = sc;
    }
    /**
     * Muestra el saldo de todas las cuentas del usuario.
     *
     * @param user Usuario cuyos saldos se mostrarán
     */
    public void viewBalance(User user) {
        System.out.println("\n--- SUS SALDOS ---");
        for (BankAccount a : user.getBankAccounts()) {
            System.out.println(a.accountAlias + ": " + a.getBalance() + "€");
        }
    }

    /**
     * Deposita dinero en una cuenta seleccionada.
     *
     * @param user Usuario que realiza el depósito
     */
    public void deposit(User user) {
        BankAccount acc = selectUserAccount(user, sc);
        if (acc != null) {
            System.out.print("Monto a depositar: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            acc.deposit(amount);
            System.out.println("Depósito realizado exitosamente.");
        }
    }

    /**
     * Retira dinero de una cuenta seleccionada.
     *
     * @param user Usuario que realiza el retiro
     */
    public void withdraw(User user) {
        BankAccount acc = selectUserAccount(user, sc);
        if (acc != null) {
            System.out.print("Monto a retirar: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            acc.withdraw(amount);
            System.out.println("Retiro realizado exitosamente.");
        }
    }

    /**
     * Transfiere dinero entre cuentas.
     *
     * @param user Usuario que realiza la transferencia
     */
    public void transfer(User user) {
        BankAccount orig = selectUserAccount(user, sc);
        if (orig == null) {
            System.out.println(" No se seleccionó una cuenta origen.");
            return;
        }

        System.out.println("\n=== TRANSFERENCIA BANCARIA ===");
        System.out.println("Cuenta origen: " + orig.accountAlias + " (" + orig.IBAN + ")");
        System.out.printf("Saldo disponible: $%.2f%n", orig.getBalance());

        System.out.print("\nIBAN Destino: ");
        String iban = sc.nextLine().trim().toUpperCase().replaceAll("\\s+", "");

        // Validar formato básico de IBAN
        if (!iban.matches("ES\\d{22}")) {
            System.out.println("  Formato de IBAN inválido. Debe ser ES seguido de 22 dígitos.");
            System.out.println("  Ejemplo: ES7921000813610123456789");
            return;
        }

        // Busca la cuenta destino por IBAN
        BankAccount dest = accounts.stream()
                .filter(a -> a.getIBAN().replaceAll("\\s+", "").equalsIgnoreCase(iban))
                .findFirst()
                .orElse(null);

        if (dest == null) {
            System.out.println("✗ Cuenta destino no encontrada.");
            return;
        }

        // VERIFICAR QUE NO SEA LA MISMA CUENTA
        if (orig == dest || orig.IBAN.replaceAll("\\s+", "").equals(dest.getIBAN().replaceAll("\\s+", ""))) {
            System.out.println(" Error: No puedes transferir a la misma cuenta.");
            return;
        }

        // Mostrar información de la cuenta destino
        System.out.println("\n✓ Cuenta destino encontrada:");
        System.out.println("  Alias: " + dest.accountAlias);
        System.out.println("  Titular: " + findAccountOwner(dest, people));

        // Solicitar monto
        System.out.print("\nMonto a transferir: $");
        try {
            double amount = sc.nextDouble();
            sc.nextLine();

            // VALIDACIONES DEL MONTO
            if (amount <= 0) {
                System.out.println(" El monto debe ser mayor a 0.");
                return;
            }

            if (amount > orig.getBalance()) {
                System.out.printf(" Saldo insuficiente. Saldo actual: $%.2f%n", orig.getBalance());
                return;
            }

            // Confirmación para montos grandes
            if (amount > 1000) {
                System.out.print("¿Confirmar transferencia? (S/N): ");
                if (!sc.nextLine().trim().equalsIgnoreCase("S")) {
                    System.out.println("✗ Transferencia cancelada.");
                    return;
                }
            }

            // Mostrar resumen
            orig.transfer(amount,dest);
            System.out.println("\n Transferencia Completada ");

        } catch (Exception e) {
            System.out.println("✗ Error: Monto inválido.");
            sc.nextLine();
        }
    }

    /**
     * Recarga saldo de teléfono móvil desde una cuenta.
     *
     * @param user Usuario que realiza la recarga
     */
    public void rechargeSIM(User user) {
        BankAccount acc = selectUserAccount(user, sc);
        if (acc == null) return;

        System.out.println("\n=== RECARGA DE SALDO MÓVIL ===");
        System.out.println("Cuenta seleccionada: " + acc.accountAlias);
        System.out.printf("Saldo disponible: $%.2f%n", acc.getBalance());

        String phoneNumber = "";

        // MOSTRAR NÚMEROS FRECUENTES SI EXISTEN
        if (user.hasFrequentNumbers()) {
            user.displayFrequentNumbers();

            System.out.println("\n--- OPCIONES ---");
            System.out.println("[1] Seleccionar un número frecuente");
                System.out.println("[2] Ingresar un nuevo número");
                System.out.print("\nSeleccione una opción: ");

                try {
                    int option = sc.nextInt();
                    sc.nextLine(); // Limpiar buffer

                    if (option == 1) {
                        System.out.print("Seleccione el número (1-" + user.getFrequentNumbers().size() + "): ");
                        int numIndex = sc.nextInt();
                        sc.nextLine();

                        phoneNumber = user.getFrequentNumberByIndex(numIndex);
                        if (phoneNumber != null) {
                            System.out.println("✓ Número seleccionado: " + phoneNumber);
                        } else {
                            System.out.println("✗ Opción inválida. Ingrese un nuevo número.");
                            option = 2;
                        }
                    }

                    if (option == 2) {
                        System.out.print("Ingrese el número de teléfono (9 dígitos mínimo): ");
                        phoneNumber = sc.nextLine().trim();

                        // Validar número básico
                        if (phoneNumber.matches("\\d{9,15}")) {
                            System.out.print("¿Guardar este número como frecuente? (S/N): ");
                            String saveOption = sc.nextLine().trim();
                            if (saveOption.equalsIgnoreCase("S")) {
                                user.addFrequentNumber(phoneNumber);
                                System.out.println("✓ Número guardado en favoritos.");
                            }
                        } else {
                            System.out.println("⚠ Formato de número inválido. Se continuará sin guardar.");
                        }
                    }

                } catch (Exception e) {
                    System.out.println("✗ Error en la selección. Intente nuevamente.");
                    sc.nextLine();
                    return;
                }
            } else {
                // SI NO TIENE NÚMEROS FRECUENTES
                System.out.print("Ingrese el número de teléfono para recargar (9 dígitos mínimo): ");
                phoneNumber = sc.nextLine().trim();

                // Validar y ofrecer guardar
                if (phoneNumber.matches("\\d{9,15}")) {
                    System.out.print("¿Guardar este número como frecuente? (S/N): ");
                    String saveOption = sc.nextLine().trim();
                    if (saveOption.equalsIgnoreCase("S")) {
                        user.addFrequentNumber(phoneNumber);
                        System.out.println("✓ Número guardado en favoritos.");
                    }
                }
            }

            // VALIDAR QUE TENEMOS UN NÚMERO
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                System.out.println("✗ Error: No se ingresó un número de teléfono válido.");
                return;
            }

            // PEDIR MONTO
            System.out.print("\nMonto a recargar: $");
            try {
                double amount = sc.nextDouble();
                sc.nextLine(); // Limpiar buffer

                if (amount <= 0) {
                    System.out.println("✗ El monto debe ser mayor a 0.");
                    return;
                }

                if (amount > 1000) {
                    System.out.print("⚠ Recarga superior a $1000. ¿Confirmar? (S/N): ");
                    String confirm = sc.nextLine().trim();
                    if (!confirm.equalsIgnoreCase("S")) {
                        System.out.println("✗ Recarga cancelada.");
                        return;
                    }
                }

                // REALIZAR LA RECARGA
                System.out.println("\nProcesando recarga...");
                acc.rechargeSIM(amount, phoneNumber);

                System.out.println("\n RECARGA COMPLETADA");
                System.out.println("   Número: " + phoneNumber);
                System.out.printf("   Monto: $%.2f%n", amount);
                System.out.printf("   Nuevo saldo: $%.2f%n", acc.getBalance());

            } catch (Exception e) {
                System.out.println("✗ Error: Monto inválido.");
                sc.nextLine();
            }
    }


    /**
     * Muestra el historial de movimientos de una cuenta con opciones de filtrado
     *
     * @param user Usuario cuyo historial se mostrará
     */
    public void showMovementHistory(User user) {
        BankAccount acc = selectUserAccount(user, sc);
        if (acc != null) {
            System.out.println("\n--- HISTORIAL DE MOVIMIENTOS ---");
            System.out.println(" Cuenta: " + acc.accountAlias);
            System.out.println(" IBAN: " + acc.getIBAN());
            System.out.println(" Saldo actual: " + acc.getBalance() + "€");
            System.out.println("*********************************************");
            // Opciones de visualización
            System.out.println("1. Ver todos los movimientos");
            System.out.println("2. Ver últimos 10 movimientos");
            System.out.print("Seleccione opción: ");

            if (sc.hasNextInt()) {
                int opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1 -> acc.showMovementHistory();
                    case 2 -> showLast10Movements(acc);
                    default -> acc.showMovementHistory();
                }
            } else {
                sc.nextLine();
                acc.showMovementHistory();
            }
        }
    }

    /**
     * Muestra los últimos 10 movimientos
     */
    private void showLast10Movements(BankAccount acc){
        List<Movement> movements = acc.getMovements();
        if (movements.isEmpty()){
            System.out.println(" No hay movimientos registrados.");
            return;
        }

        System.out.println("\n ==== Últimos 10 Movimientos ====");
        int start = Math.max(0, movements.size() - 10);

        for (int i = movements.size() -1; i >= start; i--){
            System.out.println(movements.get(i));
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
            BankAccount acc = user.getBankAccounts().get(i);
            System.out.println((i + 1) + ". " + acc.accountAlias + " [" + acc.getBalance() + "€]");
        }
        System.out.print("Seleccione cuenta (1-" + user.getBankAccounts().size() + "): ");

        int choice = sc.nextInt() - 1;
        sc.nextLine();

        return (choice >= 0 && choice < user.getBankAccounts().size()) ?
                user.getBankAccounts().get(choice) : null;
    }

    /**
     * Encuentra el nombre del titular de una cuenta bancaria.
     * @param account Cuenta a buscar
     * @param people Lista de todas las personas del sistema
     * @return Nombre del titular o "Desconocido" si no se encuentra
     */
    private String findAccountOwner(BankAccount account, List<Person> people) {
        if (account == null || people == null) {
            return "Desconocido";
        }

        return people.stream()
                .filter(person -> person instanceof User)
                .map(person -> (User) person)
                .filter(user -> user.getBankAccounts() != null && user.getBankAccounts().contains(account))
                .map(user -> user.name + " (ID: " + user.getId() + ")")
                .findFirst()
                .orElse("Desconocido");
    }
}
