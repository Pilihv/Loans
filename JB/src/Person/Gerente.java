package Person;

import java.io.Serializable;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Representa a un gerente del banco, con permisos especiales.
 * Puede registrar tanto clientes como personal (empleados/gerentes).
 *
 * @author Scrum5
 * @version 4.0
 */
public class Gerente extends Employee implements Serializable {

    public Gerente(String name, String password, String birthDate, int id) {
        super(name, password, birthDate, id);
        this.employeeId = id; // Usamos el ID proporcionado
        this.active = true;
    }
    /**
     * Registra nuevo personal (empleado o gerente).
     * @return La persona registrada o null si hay error
     */
    public Person registerStaff() {
        Scanner sc = new Scanner(System.in);

        System.out.println("\n--- REGISTRO DE NUEVO PERSONAL ---");
        System.out.println("1. Empleado");
        System.out.println("2. Gerente");
        System.out.print("Seleccione tipo: ");

        int tipo = 0;
        try {
            tipo = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Opción no válida.");
            return null;
        }

        System.out.print("Nombre: ");
        name = sc.nextLine();

        System.out.print("Fecha de nacimiento (DD/MM/AAAA): ");
        birthDate = sc.nextLine();
        if (!checkDate(birthDate)) {
            System.out.println("Fecha no válida.");
            return null;
        }

        password = sc.nextLine();
        do {
            System.out.print("Contraseña (mínimo 8 caracteres, mayúscula, minúscula, número y símbolo): ");
            password = sc.nextLine();
            if (!checkPassword(password)) {
                System.out.println("La contraseña no cumple los requisitos de seguridad.");
            }
        } while (!checkPassword(password));

        if (tipo == 1) {
            Employee newEmp = new Employee(name, password, birthDate, employeeId);
            System.out.println("Empleado registrado con éxito. ID: EMP" + newEmp.employeeId);
            return newEmp;
        } else if (tipo == 2) {
            int newId = ++lastEmployeeId;
            Gerente newGer = new Gerente(name, password, birthDate, newId);
            System.out.println("Gerente registrado con éxito. ID: EMP" + newGer.employeeId);
            return newGer;
        } else {
            System.out.println("Tipo no válido.");
            return null;
        }
    }


    /**
     * Desbloquea cualquier cuenta (incluyendo personal).
     * @param people Lista de personas del sistema
     * @param sc Scanner para entrada de datos
     */
    public void unlockAnyAccount(List<Person> people, Scanner sc) {
        System.out.println("\n--- DESBLOQUEAR CUALQUIER CUENTA ---");
        System.out.print("ID de la persona (DNI para clientes, EMP# para personal): ");
        String id = sc.nextLine();

        for (Person p : people) {
            if (p.getId().equals(id)) { // Usamos getId() para todos
                if (!p.active) {
                    p.active = true;
                    System.out.println("Cuenta desbloqueada correctamente.");
                    return;
                } else {
                    System.out.println("La cuenta ya está activa.");
                    return;
                }
            }
        }
        System.out.println("Persona no encontrada.");
    }

    @Override
    public String getId() {
        return "GER" + employeeId; // Formato: GER1, GER2, etc.
    }

    @Override
    public String toString() {
        return String.format("Gerente: %s (ID: GER%d)", name, employeeId);
    }
}