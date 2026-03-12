package Service;

import Account.*;
import Person.*;
import java.util.List;
import java.util.stream.Collectors;

public class StatisticsService {
    private List<Person> people;
    private List<BankAccount> accounts;

    public StatisticsService(List<Person> people, List<BankAccount> accounts) {
        this.people = people;
        this.accounts = accounts;
    }

    /**
     * Muestra estadísticas del sistema (solo gerente)
     */
    public void showSystemStatistics(List<Person> people, List<BankAccount> accounts) {
        long totalClientes = people.stream().filter(p -> p instanceof User).count();
        long totalEmpleados = people.stream().filter(p -> p instanceof Employee && !(p instanceof Gerente)).count();
        long totalGerentes = people.stream().filter(p -> p instanceof Gerente).count();
        long cuentasActivas = people.stream().filter(p -> p.active).count();
        long cuentasBloqueadas = people.stream().filter(p -> !p.active).count();
        double saldoTotal = accounts.stream()
                .mapToDouble(BankAccount::getBalance)
                .sum();
        System.out.println(" Estadísticas del sistema ");
        System.out.println(" Total clientes: " + totalClientes);
        System.out.println(" Total empleados: " + totalEmpleados);
        System.out.println(" Total gerentes: " + totalGerentes);
        System.out.println(" Cuentas activas: " + cuentasActivas);
        System.out.println(" Cuentas bloqueadas: " + cuentasBloqueadas);
        System.out.println(" Total cuentas bancarias: " + accounts.size());
        System.out.println(" Saldo total en el banco: " + String.format("%.2f", saldoTotal) + "€");

        // Clientes con deudas
        List<User> deudores = people.stream()
                .filter(p -> p instanceof User)
                .map(p -> (User) p)
                .filter(u -> u.getBankAccounts().stream().anyMatch(account -> account.getBalance() < 0))
                .collect(Collectors.toList());

        System.out.println(" Clientes con deudas: " + deudores.size());
        if (!deudores.isEmpty()) {
            System.out.println(" Lista de deudores: ");
            deudores.forEach(u -> {
                double deudaTotal = u.getBankAccounts().stream()
                        .mapToDouble(a -> Math.min(0, a.getBalance()))
                        .sum();
                System.out.println("  - " + u.name + ": " + String.format("%.2f", Math.abs(deudaTotal)) + "€");
            });
        }
    }
}