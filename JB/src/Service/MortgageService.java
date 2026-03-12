package Service;

import Account.*;
import Insurances.*;
import Person.User;
import PrestamosHipotecarios.*;
import java.util.List;
import java.util.Scanner;

/**
 * Servicio que gestiona el menú de hipotecas para clientes.
 * Permite visualizar opciones, contratar una hipoteca y consultar las contratadas.
 *
 * @author Scrum5
 * @version 1.0
 */
public class MortgageService {
    private InsuranceManager gestorSeguros; // Para consultar los seguros del cliente
    private Scanner sc;

    /**
     * Constructor del servicio de hipotecas.
     * @param sc Scanner compartido para entrada de datos
     * @param gestorSeguros Gestor de seguros del banco
     */
    public MortgageService(Scanner sc, InsuranceManager gestorSeguros) {
        this.sc = sc;
        this.gestorSeguros = gestorSeguros;
    }
    /**
     * Menú principal del módulo de hipotecas.
     * @param user Usuario actual (cliente)
     */
    public void menuHipotecas(User user) {
        int opcion;
        do {
            System.out.println("---- Gestión de Hipótecas ----");
            System.out.println(" 1. Ver opciones de hipóteca ");
            System.out.println(" 2. Contratar una hipóteca");
            System.out.println(" 3. Ver mis hipotecas");
            System.out.println(" 4. Volver");
            System.out.println("Opción: ");
            opcion = sc.nextInt();
            sc.nextLine();
            switch (opcion) {
                case 1 -> mostrarOpciones();
                case 2 -> contratarHipoteca(user);
                case 3 -> verMisHipotecas(user);
                case 4 -> System.out.println("Volviendo...");
                default -> System.out.println("Opción inválida.");
            }
        } while (opcion != 4);
    }

    /**
     * Muestra un listado de todas las opciones de hipoteca disponibles.
     */
    private void mostrarOpciones() {
        System.out.println("\n=== OPCIONES DE HIPOTECA (plazos 20, 30 o 40 años) ===");
        System.out.println("FIJAS:");
        System.out.println("  - 20 años: 2,1% TAE - Exige: nómina + 3 seguros");
        System.out.println("  - 30 años: 3,1% TAE - Exige: nómina + 2 seguros");
        System.out.println("  - 40 años: 4,0% TAE - Exige: nómina + 1 seguro");
        System.out.println("\nVARIABLES (Euríbor 2,23% + 0,7% = 2,93%):");
        System.out.println("  - 20 años: 2,93% TAE - Exige: nómina + 3 seguros");
        System.out.println("  - 30 años: 2,93% TAE - Exige: nómina + 2 seguros");
        System.out.println("  - 40 años: 2,93% TAE - Exige: nómina + 1 seguro");
        System.out.println("\nMIXTAS (5 primeros años fijos al 3%):");
        System.out.println("  - 20 años: 3% fijo 5 años, luego variable - Exige: nómina + 3 seguros");
        System.out.println("  - 30 años: 3% fijo 5 años, luego variable - Exige: nómina + 2 seguros");
        System.out.println("  - 40 años: 3% fijo 5 años, luego variable - Exige: nómina + 1 seguro");
        System.out.println("\nMIXTAS (10 primeros años fijos al 4%):");
        System.out.println("  - 20 años: 4% fijo 10 años, luego variable - Exige: nómina + 3 seguros");
        System.out.println("  - 30 años: 4% fijo 10 años, luego variable - Exige: nómina + 2 seguros");
        System.out.println("  - 40 años: 4% fijo 10 años, luego variable - Exige: nómina + 1 seguro");
    }

    /**
     * Proceso de contratación de una hipoteca.
     * @param usuario Cliente que desea contratar
     */
    private void contratarHipoteca(User usuario) {
        System.out.println("\n--- CONTRATACIÓN DE HIPOTECA ---");
        System.out.print("Importe del préstamo (€): ");
        double capital = leerDouble();
        if (capital <= 0) {
            System.out.println("Importe no válido.");
            return;
        }

        System.out.println("Seleccione tipo de hipoteca:");
        System.out.println("1. Fija");
        System.out.println("2. Variable");
        System.out.println("3. Mixta (5 años fijos)");
        System.out.println("4. Mixta (10 años fijos)");
        System.out.print("Opción: ");
        int tipo = leerEntero();

        System.out.print("Plazo (20, 30 o 40 años): ");
        int plazo = leerEntero();
        if (plazo != 20 && plazo != 30 && plazo != 40) {
            System.out.println("Plazo no válido.");
            return;
        }

        // Verificar exigencias antes de crear la hipoteca
        boolean cumple = verificarExigencias(usuario, plazo);
        if (!cumple) {
            System.out.println("No cumple la exigencia: debe tener la nómina domiciliada.");
            boolean gestionOk = gestionarRequisitos(usuario, plazo);
            if (!gestionOk) {
                return;
            }
        }

        // Crear la hipoteca según el tipo
        Hipoteca hipoteca = null;
        try {
            switch (tipo) {
                case 1 -> hipoteca = new HipotecaFija(usuario, capital, plazo);
                case 2 -> hipoteca = new HipotecaVariable(usuario, capital, plazo);
                case 3 -> hipoteca = new HipotecaMixta(usuario, capital, plazo, "5");
                case 4 -> hipoteca = new HipotecaMixta(usuario, capital, plazo, "10");
                default -> {
                    System.out.println("Tipo no válido.");
                    return;
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        // Mostrar resumen y confirmar
        System.out.println("\nResumen de la hipoteca:");
        System.out.println(hipoteca);
        System.out.println("Fecha de inicio: " + hipoteca.getFechaInicio());
        System.out.println("Fecha de fin: " + hipoteca.getFechaFin());
        System.out.println("Interés mensual equivalente: " + String.format("%.4f%%", hipoteca.getInteresNominalAnual() / 12));

        System.out.print("\n¿Confirmar contratación? (S/N): ");
        String confirmar = sc.nextLine();
        if (confirmar.equalsIgnoreCase("S")) {
            usuario.addHipoteca(hipoteca);
            System.out.println("¡Hipoteca contratada con éxito!");
        } else {
            System.out.println("Contratación cancelada.");
        }
    }
    /**
     * Verifica si el cliente cumple las exigencias para un plazo dado.
     * @return true si cumple, false en caso contrario
     */
    private boolean verificarExigencias(User usuario, int plazo) {
        boolean tieneNomina = usuario.isNominaDomiciliada();
        int numSeguros = obtenerNumeroSegurosActivos(usuario);
        int segurosReq = getSegurosRequeridos(plazo);
        return tieneNomina && numSeguros >= segurosReq;
    }
    /**
     * Submenú para gestionar los requisitos (domiciliar nómina y contratar seguros).
     * @param usuario Cliente
     * @param plazo Plazo de la hipoteca (para saber cuántos seguros se necesitan)
     * @return true si después de las gestiones se cumplen los requisitos, false si el usuario cancela
     */
    private boolean gestionarRequisitos(User usuario, int plazo) {
        int segurosNecesarios = getSegurosRequeridos(plazo);

        while (true) {
            boolean tieneNomina = usuario.isNominaDomiciliada();
            int segurosActuales = obtenerNumeroSegurosActivos(usuario);

            System.out.println("\n--- GESTIÓN DE REQUISITOS PARA LA HIPOTECA ---");
            System.out.println("Estado actual:");
            System.out.println("  Nómina domiciliada: " + (tieneNomina ? "Sí" : "No"));
            System.out.println("  Seguros activos: " + segurosActuales + " (necesitas " + segurosNecesarios + ")");

            if (tieneNomina && segurosActuales >= segurosNecesarios) {
                System.out.println("¡Ya cumples todos los requisitos! Puedes continuar con la contratación.");
                return true;
            }

            System.out.println("\nOpciones:");
            if (!tieneNomina) {
                System.out.println("1. Domiciliar nómina");
            }
            if (segurosActuales < segurosNecesarios) {
                System.out.println("2. Contratar un seguro de vida básico (te ayudará a cumplir)");
            }
            System.out.println("3. Volver al menú de hipotecas (cancelar contratación)");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero();
            if (opcion == 1 && !tieneNomina) {
                domiciliarNomina(usuario);
            } else if (opcion == 2 && segurosActuales < segurosNecesarios) {
                // Abrir el menú completo de seguros para que el cliente contrate el que desee
                System.out.println("\nAccediendo al menú de seguros...");
                InsuranceMenu menuSeguros = new InsuranceMenu(usuario);
                menuSeguros.showMainMenu();
                // Después de contratar, guardamos los cambios
                gestorSeguros.saveToFile("insurances.dat");
            } else if (opcion == 3) {
                System.out.println("Contratación cancelada.");
                return false;
            } else {
                System.out.println("Opción no válida.");
            }
        }
    }

    /**
     * Domicilia la nómina del cliente (cambia el flag a true).
     */
    private void domiciliarNomina(User usuario) {
        if (usuario.isNominaDomiciliada()) {
            System.out.println("Ya tiene la nómina domiciliada.");
        } else {
            usuario.setNominaDomiciliada(true);
            System.out.println("Nómina domiciliada correctamente.");
        }
    }

    /**
     * Devuelve el número de seguros requeridos según el plazo.
     * @param plazo años de la hipoteca
     * @return número de seguros exigidos
     */
    private int getSegurosRequeridos(int plazo) {
        switch (plazo) {
            case 20: return 3;
            case 30: return 2;
            case 40: return 1;
            default: return 0;
        }
    }

    /**
     * Obtiene la cantidad de seguros activos que tiene el usuario.
     * @param usuario Cliente
     * @return Número de seguros activos
     */
    private int obtenerNumeroSegurosActivos(User usuario) {
        List<Insurance> seguros = gestorSeguros.getInsurancesByPerson(usuario);
        return (int) seguros.stream().filter(Insurance::isActive).count();
    }

    /**
     * Muestra las hipotecas que el usuario tiene contratadas.
     * @param usuario Cliente
     */
    private void verMisHipotecas(User usuario) {
        List<Hipoteca> hipotecas = usuario.getHipotecas();
        if (hipotecas.isEmpty()) {
            System.out.println("No tiene hipotecas contratadas.");
            return;
        }
        System.out.println("\n--- MIS HIPOTECAS ---");
        for (int i = 0; i < hipotecas.size(); i++) {
            System.out.println((i + 1) + ". " + hipotecas.get(i));
        }
    }

    // Métodos auxiliares para leer datos del scanner
    private int leerEntero() {
        while (!sc.hasNextInt()) {
            System.out.print("Por favor, introduzca un número: ");
            sc.next();
        }
        int num = sc.nextInt();
        sc.nextLine();
        return num;
    }

    private double leerDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("Por favor, introduzca un número: ");
            sc.next();
        }
        double num = sc.nextDouble();
        sc.nextLine();
        return num;
    }
}
