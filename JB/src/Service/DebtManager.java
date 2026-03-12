package Service;

import Account.*;
import Person.*;
import Store.*;
import Data.*;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Gestiona la morosidad y cierres mensuales.
 */
public class DebtManager {
    private List<Person> people;
    private List<BankAccount> accounts;
    private Scanner sc;

    public DebtManager(List<Person> people, List<BankAccount> accounts, Scanner sc) {
        this.people = people;
        this.accounts = accounts;
        this.sc = sc;
    }

    /**
     * Procesa el cierre mensual de deudas de un usuario.
     * Aplica pagos automáticos y escalada de sanciones por morosidad.
     *
     * @param user Usuario a procesar
     */
    // --- LÓGICA DE CIERRE DE MES Y MOROSIDAD ---
    public void executeMonthlyClosing(User user) {
        System.out.println("\n--- PROCESANDO CIERRE DE MES ---");
        StandardCreditAccount creditAcc = null;

        // Busca la cuenta de crédito del usuario
        for (BankAccount acc : user.getBankAccounts()) {
            if (acc instanceof StandardCreditAccount) {
                creditAcc = (StandardCreditAccount) acc;
                break;
            }
        }

        // Verifica si hay deudas que procesar
        if (creditAcc == null || creditAcc.getBalance() >= 0) {
            System.out.println("No hay deudas de crédito que procesar.");
            return;
        }

        double debt = Math.abs(creditAcc.getBalance());  // Convierte saldo negativo a positivo

        // Paso 1: Intenta pagar con cuentas de débito
        // Cobro automático desde cuentas de débito
        for (BankAccount acc : user.getBankAccounts()) {
            if (acc instanceof StandardDebitAccount && debt > 0) {
                double usable = Math.max(0, acc.getBalance());  // Solo saldo positivo
                double payment = Math.min(usable, debt);
                acc.setBalance(acc.getBalance() - payment);
                creditAcc.setBalance(creditAcc.getBalance() + payment);
                debt -= payment;
                System.out.println("Saldados " + payment + "€ desde " + acc.accountAlias);
            }
        }

        // Paso 2: Aplica sanciones si aún hay deuda
        // Escalada de sanciones
        if (creditAcc.getBalance() < 0) {
            creditAcc.setMonthsInDebt(creditAcc.getMonthsInDebt() + 1);
            int m = creditAcc.getMonthsInDebt();

            // Escalada de sanciones progresivas
            if (m == 1) {
                System.out.println("ESTADO: DEUDOR. Crédito bloqueado.");
            } else if (m == 2) {
                System.out.println("ESTADO: MOROSO. Cuentas de débito bloqueadas.");
                for (BankAccount a : user.getBankAccounts()) {
                    if (a instanceof StandardDebitAccount) {
                        ((StandardDebitAccount) a).setBlockedByDebt(true);
                    }
                }
            } else if (m >= 3) {
                System.out.println("!!! URGENTE: SOLICITUD DE EMBARGO JUDICIAL GENERADA !!!");
            }
        } else {
            // Deuda completamente pagada
            System.out.println("¡Deuda liquidada con éxito!");
            creditAcc.setMonthsInDebt(0);
            // Desbloquea cuentas de débito si estaban bloqueadas
            for (BankAccount a : user.getBankAccounts()) {
                if (a instanceof StandardDebitAccount) {
                    ((StandardDebitAccount) a).setBlockedByDebt(false);
                }
            }
        }
    }


    /**
     * Procesa los pagos mensuales de las compras financiadas del usuario.
     * Intenta cobrar el plazo de cada compra pendiente desde una cuenta de débito.
     * Si no hay saldo suficiente, se registra como impago (podría generar deuda o bloqueos).
     */
    private void procesarPagosFinanciacion(User user) {
        List<Compra> compras = user.obtenerCompras();
        boolean algunPagoRealizado = false;

        // Buscar una cuenta de débito del usuario (prioritaria) o crédito como alternativa
        StandardDebitAccount cuentaDebito = null;
        StandardCreditAccount cuentaCredito = null;
        for (BankAccount acc : user.getBankAccounts()) {
            if (cuentaDebito == null && acc instanceof StandardDebitAccount) {
                cuentaDebito = (StandardDebitAccount) acc;
            }
            if (cuentaCredito == null && acc instanceof StandardCreditAccount) {
                cuentaCredito = (StandardCreditAccount) acc;
            }
        }

        if (cuentaDebito == null && cuentaCredito == null) {
            System.out.println("El usuario no tiene cuentas para pagar financiación.");
            return;
        }

        for (Compra compra : compras) {
            if (compra.tienePlazoPendiente()) {
                double importePlazo = compra.getProximoPlazo();
                boolean pagado = false;

                // Intentar pagar con cuenta de débito primero
                if (cuentaDebito != null && !cuentaDebito.isBlockedByDebt()) {
                    if (cuentaDebito.getBalance() >= importePlazo) {
                        // Realizar el pago
                        cuentaDebito.withdraw(importePlazo);
                        compra.pagarPlazo();
                        System.out.printf("Pagado plazo de %.2f€ de compra #%d desde cuenta débito %s%n",
                                importePlazo, compra.getIdCompra(), cuentaDebito.accountAlias);
                        pagado = true;
                        algunPagoRealizado = true;
                    }
                }

                // Si no se pudo con débito, intentar con crédito (si existe y no está bloqueado)
                if (!pagado && cuentaCredito != null && cuentaCredito.getMonthsInDebt() == 0) {
                    // Verificar límite de crédito
                    if (cuentaCredito.getBalance() - importePlazo >= -cuentaCredito.getCreditLimit()) {
                        cuentaCredito.withdraw(importePlazo);
                        compra.pagarPlazo();
                        System.out.printf("Pagado plazo de %.2f€ de compra #%d desde cuenta crédito %s%n",
                                importePlazo, compra.getIdCompra(), cuentaCredito.accountAlias);
                        pagado = true;
                        algunPagoRealizado = true;
                    }
                }

                // Si no se pudo pagar, registrar impago (podríamos llevar contador de impagos en Compra o User)
                if (!pagado) {
                    System.out.printf("⚠️ IMPAGO: No se pudo cobrar el plazo de %.2f€ de la compra #%d%n",
                            importePlazo, compra.getIdCompra());
                    // Aquí podríamos incrementar un contador de impagos en la compra o en el usuario
                    // Por ahora solo informamos.
                }
            }
        }

        if (!algunPagoRealizado) {
            System.out.println("No se procesaron pagos de financiación este mes.");
        }
    }

    /**
     * Permite al gerente perdonar deudas de clientes morosos.
     * Resetea saldos negativos y estados de bloqueo.
     */
    public void manageDebtors() {
        // Filtra solo usuarios con cuentas con saldo negativo
        List<User> debtors = people.stream()
                .filter(p -> p instanceof User)  // Solo clientes, no staff
                .map(p -> (User) p)  // Cast a User
                .filter(u -> u.getBankAccounts().stream().anyMatch(a -> a.getBalance() < 0))
                .collect(Collectors.toList());

        if (debtors.isEmpty()) {
            System.out.println("No hay clientes con deudas.");
            return;
        }

        // Muestra lista de deudores
        System.out.println("\n--- CLIENTES CON DEUDAS ---");
        for (int i = 0; i < debtors.size(); i++) {
            System.out.println((i + 1) + ". " + debtors.get(i).name);
        }

        System.out.print("Seleccione cliente para PERDONAR deuda (0 para cancelar): ");
        int idx = sc.nextInt() - 1;
        sc.nextLine();

        if (idx >= 0 && idx < debtors.size()) {
            User u = debtors.get(idx);
            // Perdona todas las deudas del cliente seleccionado
            for (BankAccount a : u.getBankAccounts()) {
                if (a instanceof StandardCreditAccount c) {
                    c.setBalance(0);  // Elimina deuda
                    c.setMonthsInDebt(0);  // Reinicia contador de morosidad
                }
                if (a instanceof StandardDebitAccount d) {
                    d.setBlockedByDebt(false);  // Desbloquea cuenta
                }
            }
            System.out.println("Deuda perdonada para " + u.name);
        }
    }
}
