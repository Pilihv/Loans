package Insurances;

import Person.User;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Menu interactivo para la gestion de seguros en consola.
 */
public class InsuranceMenu {
    private Scanner scanner;
    private InsuranceManager insuranceManager;
    private User currentUser;
    private DateTimeFormatter dateFormatter;

    public InsuranceMenu(User currentUser) {
        this.scanner = new Scanner(System.in);
        this.insuranceManager = new InsuranceManager();
        this.currentUser = currentUser;
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        insuranceManager.loadFromFile("insurances.dat");
    }

    public void showMainMenu() {
        int option;
        do {
            System.out.println("\n--- SEGUROS DEL BANCO ---");
            System.out.println("1. Contratar nuevo seguro");
            System.out.println("2. Ver mis seguros");
            System.out.println("3. Buscar seguro");
            System.out.println("4. Ver total primas");
            System.out.println("5. Renovar seguro");
            System.out.println("6. Cancelar seguro");
            System.out.println("7. Guardar y salir");
            System.out.print("Seleccione una opcion: ");

            option = readInt();

            switch(option) {
                case 1 -> contractInsurance();
                case 2 -> viewMyInsurances();
                case 3 -> searchInsurance();
                case 4 -> viewTotalPremiums();
                case 5 -> renewInsurance();
                case 6 -> cancelInsurance();
                case 7 -> {
                    insuranceManager.saveToFile("insurances.dat");
                    System.out.println("Datos guardados correctamente. Hasta pronto!");
                }
                default -> System.out.println("Opcion no valida");
            }
        } while(option != 7);
    }

    private void contractInsurance() {
        System.out.println("\n--- CONTRATAR SEGURO ---");
        System.out.println("1. Seguro de Vida");
        System.out.println("2. Seguro de Hogar");
        System.out.println("3. Seguro de Auto");
        System.out.println("4. Seguro de Salud");
        System.out.println("5. Volver");
        System.out.print("Que tipo de seguro desea contratar? ");

        int type = readInt();

        switch(type) {
            case 1 -> contractLifeInsurance();
            case 2 -> contractHomeInsurance();
            case 3 -> contractCarInsurance();
            case 4 -> contractHealthInsurance();
            case 5 -> {}
            default -> System.out.println("Opcion no valida");
        }
    }

    private void contractLifeInsurance() {
        System.out.println("\nCONTRATACION DE SEGURO DE VIDA");
        System.out.println("--------------------------------");

        Insurance.CoverageLevel coverage = selectCoverageLevel();

        System.out.print("Capital asegurado (ej: 50000): ");
        double capital = readDouble();

        System.out.println("\nEstado de salud:");
        System.out.println("1. Excelente (sin problemas de salud)");
        System.out.println("2. Buena (problemas menores controlados)");
        System.out.println("3. Regular (condiciones cronicas controladas)");
        System.out.println("4. Mala (condiciones de salud significativas)");
        System.out.print("Seleccione su estado de salud: ");

        LifeInsurance.HealthCondition health = switch(readInt()) {
            case 1 -> LifeInsurance.HealthCondition.EXCELLENT;
            case 2 -> LifeInsurance.HealthCondition.GOOD;
            case 3 -> LifeInsurance.HealthCondition.FAIR;
            default -> LifeInsurance.HealthCondition.POOR;
        };

        LifeInsurance insurance = new LifeInsurance(currentUser, coverage, capital, health);
        insuranceManager.addInsurance(insurance);

        System.out.println("\nSeguro de vida contratado con exito!");
        showInsuranceDetails(insurance);
    }

    private void contractHomeInsurance() {
        System.out.println("\nCONTRATACION DE SEGURO DE HOGAR");
        System.out.println("--------------------------------");

        Insurance.CoverageLevel coverage = selectCoverageLevel();

        System.out.print("Direccion de la vivienda: ");
        scanner.nextLine();
        String address = scanner.nextLine();

        System.out.print("Ciudad: ");
        String city = scanner.nextLine();

        System.out.print("Metros cuadrados: ");
        double squareMeters = readDouble();

        System.out.print("Valor de la vivienda (EUR): ");
        double propertyValue = readDouble();

        System.out.print("Valor del contenido (EUR): ");
        double contentValue = readDouble();

        HomeInsurance insurance = new HomeInsurance(currentUser, coverage, propertyValue,
                contentValue, squareMeters, address, city);

        System.out.print("\nTiene sistema de seguridad? (S/N): ");
        scanner.nextLine();
        String security = scanner.nextLine().toUpperCase();
        if (security.equals("S")) {
            insurance.setSecuritySystem(true);
        }

        insuranceManager.addInsurance(insurance);

        System.out.println("\nSeguro de hogar contratado con exito!");
        showInsuranceDetails(insurance);
    }

    private void contractCarInsurance() {
        System.out.println("\nCONTRATACION DE SEGURO DE AUTO");
        System.out.println("--------------------------------");

        Insurance.CoverageLevel coverage = selectCoverageLevel();

        System.out.print("Matricula: ");
        scanner.nextLine();
        String licensePlate = scanner.nextLine();

        System.out.print("Marca: ");
        String brand = scanner.nextLine();

        System.out.print("Modelo: ");
        String model = scanner.nextLine();

        System.out.print("Año de fabricacion: ");
        int year = readInt();

        System.out.print("Valor del vehiculo (EUR): ");
        double value = readDouble();

        CarInsurance insurance = new CarInsurance(currentUser, coverage, licensePlate,
                brand, model, year, value);

        System.out.print("\nHa tenido accidentes en los ultimos 3 años? (S/N): ");
        scanner.nextLine();
        String accidents = scanner.nextLine().toUpperCase();
        if (accidents.equals("S")) {
            insurance.registerAccident();
        }

        insuranceManager.addInsurance(insurance);

        System.out.println("\nSeguro de auto contratado con exito!");
        showInsuranceDetails(insurance);
    }

    private void contractHealthInsurance() {
        System.out.println("\nCONTRATACION DE SEGURO DE SALUD");
        System.out.println("--------------------------------");

        Insurance.CoverageLevel coverage = selectCoverageLevel();

        System.out.println("\nEs un seguro individual o familiar?");
        System.out.println("1. Individual (solo titular)");
        System.out.println("2. Familiar (incluye familiares)");
        System.out.print("Seleccione: ");

        int type = readInt();

        if (type == 1) {
            HealthInsurance insurance = new HealthInsurance(currentUser, coverage);
            insuranceManager.addInsurance(insurance);
            System.out.println("\nSeguro de salud individual contratado con exito!");
            showInsuranceDetails(insurance);
        } else {
            List<String> family = registerFamilyMembers();
            HealthInsurance insurance = new HealthInsurance(currentUser, coverage, family);
            insuranceManager.addInsurance(insurance);
            System.out.println("\nSeguro de salud familiar contratado con exito!");
            showInsuranceDetails(insurance);
        }
    }

    private List<String> registerFamilyMembers() {
        List<String> family = new ArrayList<>();
        System.out.println("\nREGISTRO DE FAMILIARES");
        System.out.println("(Deje el nombre vacio para terminar)");

        while (true) {
            System.out.print("\nNombre del familiar: ");
            scanner.nextLine();
            String name = scanner.nextLine();

            if (name.isEmpty()) break;

            family.add(name);
            System.out.println("Familiar añadido");
        }

        return family;
    }

    private Insurance.CoverageLevel selectCoverageLevel() {
        System.out.println("\nNiveles de cobertura disponibles:");
        System.out.println("1. Basico - Cobertura minima");
        System.out.println("2. Intermedio - Cobertura estandar");
        System.out.println("3. Premium - Cobertura amplia");
        System.out.println("4. Completo - Cobertura maxima");
        System.out.print("Seleccione nivel: ");

        return switch(readInt()) {
            case 1 -> Insurance.CoverageLevel.BASIC;
            case 2 -> Insurance.CoverageLevel.INTERMEDIATE;
            case 3 -> Insurance.CoverageLevel.PREMIUM;
            default -> Insurance.CoverageLevel.COMPREHENSIVE;
        };
    }

    private void viewMyInsurances() {
        List<Insurance> myInsurances = insuranceManager.getInsurancesByPerson(currentUser);

        if (myInsurances.isEmpty()) {
            System.out.println("\nNo tiene ningun seguro contratado actualmente.");
            return;
        }

        System.out.println("\nMIS SEGUROS CONTRATADOS");
        System.out.println("========================");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (int i = 0; i < myInsurances.size(); i++) {
            Insurance ins = myInsurances.get(i);
            System.out.println("\n" + (i + 1) + ". " + ins.toString());
            System.out.println("   Vigencia: " + ins.getStartDate().format(formatter) +
                    " - " + ins.getEndDate().format(formatter));
            System.out.println("   Prima mensual: EUR" + String.format("%.2f", ins.getMonthlyPremium()));
        }
    }

    private void searchInsurance() {
        System.out.print("\nNumero de poliza a buscar: ");
        scanner.nextLine();
        String policyNumber = scanner.nextLine();

        Insurance insurance = insuranceManager.findInsurance(policyNumber);

        if (insurance == null) {
            System.out.println("No se encontro ningun seguro con esa poliza.");
        } else {
            showInsuranceDetails(insurance);
        }
    }

    private void viewTotalPremiums() {
        double total = insuranceManager.getTotalAnnualPremiums();
        int activeCount = insuranceManager.getActiveInsurances().size();

        System.out.println("\nRESUMEN DE PRIMAS");
        System.out.println("=================");
        System.out.println("Seguros activos: " + activeCount);
        System.out.println("Total primas anuales: EUR" + String.format("%.2f", total));
        System.out.println("Total primas mensuales: EUR" + String.format("%.2f", total / 12));
    }

    private void renewInsurance() {
        viewMyInsurances();

        System.out.print("\nNumero de poliza a renovar: ");
        scanner.nextLine();
        String policyNumber = scanner.nextLine();

        Insurance insurance = insuranceManager.findInsurance(policyNumber);

        if (insurance == null) {
            System.out.println("No se encontro el seguro.");
            return;
        }

        if (!insurance.isActive()) {
            System.out.println("El seguro esta cancelado y no puede renovarse.");
            return;
        }

        System.out.print("Esta seguro de que desea renovar este seguro? (S/N): ");
        String confirm = scanner.nextLine().toUpperCase();

        if (confirm.equals("S")) {
            insurance.renew();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            System.out.println("Seguro renovado con exito hasta: " +
                    insurance.getEndDate().format(formatter));
            showInsuranceDetails(insurance);
        }
    }

    private void cancelInsurance() {
        viewMyInsurances();

        System.out.print("\nNumero de poliza a cancelar: ");
        scanner.nextLine();
        String policyNumber = scanner.nextLine();

        Insurance insurance = insuranceManager.findInsurance(policyNumber);

        if (insurance == null) {
            System.out.println("No se encontro el seguro.");
            return;
        }

        if (!insurance.isActive()) {
            System.out.println("El seguro ya esta cancelado.");
            return;
        }

        System.out.print("Esta seguro de que desea CANCELAR este seguro? (S/N): ");
        String confirm = scanner.nextLine().toUpperCase();

        if (confirm.equals("S")) {
            insurance.cancel();
            System.out.println("Seguro cancelado correctamente.");
        }
    }

    private void showInsuranceDetails(Insurance insurance) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        System.out.println("\nDETALLES DEL SEGURO");
        System.out.println("===================");
        System.out.println("Nº Poliza: " + insurance.getPolicyNumber());
        System.out.println("Tipo: " + insurance.getClass().getSimpleName());
        System.out.println("Nivel: " + insurance.getCoverageLevel().getDescription());
        System.out.println("Inicio: " + insurance.getStartDate().format(formatter));
        System.out.println("Fin: " + insurance.getEndDate().format(formatter));
        System.out.println("Prima mensual: EUR" + String.format("%.2f", insurance.getMonthlyPremium()));
        System.out.println("Prima anual: EUR" + String.format("%.2f", insurance.getAnnualPremium()));
        System.out.println("Estado: " + (insurance.isActive() ? "ACTIVO" : "CANCELADO"));

        if (insurance instanceof LifeInsurance life) {
            System.out.println("Capital asegurado: EUR" + String.format("%.2f", life.getInsuredCapital()));
            System.out.println("Estado salud: " + life.getHealthCondition().getDescription());
            System.out.println("Edad: " + life.getAge() + " años");
        } else if (insurance instanceof HomeInsurance home) {
            System.out.println("Direccion: " + home.getAddress() + ", " + home.getCity());
            System.out.println("Metros: " + home.getSquareMeters() + " m2");
            System.out.println("Valor propiedad: EUR" + String.format("%.2f", home.getPropertyValue()));
            System.out.println("Seguridad: " + (home.hasSecuritySystem() ? "Si" : "No"));
        } else if (insurance instanceof CarInsurance car) {
            System.out.println("Vehiculo: " + car.getBrand() + " " + car.getModel() + " (" + car.getYear() + ")");
            System.out.println("Matricula: " + car.getLicensePlate());
            System.out.println("Valor: EUR" + String.format("%.2f", car.getVehicleValue()));
            System.out.println("Edad conductor: " + car.getDriverAge() + " años");
            System.out.println("Experiencia: " + car.getYearsLicensed() + " años");
        } else if (insurance instanceof HealthInsurance health) {
            System.out.println("Beneficiarios: " + health.getNumberOfBeneficiaries());
            System.out.println("Nombres: " + String.join(", ", health.getBeneficiaryNames()));
            System.out.println("Dental: " + (health.includesDental() ? "Incluido" : "No incluido"));
            System.out.println("Copago: EUR" + String.format("%.2f", health.getCopaymentAmount()));
            System.out.println("Internacional: " + (health.hasInternationalCoverage() ? "Si" : "No"));
        }
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Por favor, introduzca un numero valido: ");
            }
        }
    }

    private double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.print("Por favor, introduzca un numero valido: ");
            }
        }
    }
}
