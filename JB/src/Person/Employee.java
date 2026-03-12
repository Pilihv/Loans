package Person;

import Account.*;
import java.io.Serializable;
import java.time.Year;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Representa a un empleado del banco (no gerente).
 * Puede registrar nuevos clientes.
 *
 * @author Scrum5
 * @version 4.0
 */
public class Employee extends Person implements Serializable {
    int employeeId;
    public static int lastEmployeeId = 0;

    public Employee(String name, String password, String birthDate, int employeeId) {
        super(name, password, birthDate);
        this.employeeId = ++lastEmployeeId;
        this.active = true;

    }
    /**
     * Registra un nuevo cliente (User) en el sistema.
     * Pide los datos por consola y valida formato.
     */
    public User registerUser() {
        Scanner sc = new Scanner(System.in);
        String name, birthdate, password;

        System.out.println("\n--- REGISTER NEW USER ---");
        System.out.print("Enter user's name and surnames: ");
        name = sc.nextLine();

        System.out.print("Fecha de nacimiento (DD/MM/AAAA): ");
        birthDate = sc.nextLine();
        if (!checkDate(birthDate)) {
            System.out.println("Fecha no válida.");
            return null;
        }

        System.out.print("DNI/NIE: ");
        String id = sc.nextLine();

        password = "";
        do {
            System.out.print("Contraseña (mínimo 8 caracteres, mayúscula, minúscula, número y símbolo): ");
            password = sc.nextLine();
            if (!checkPassword(password)) {
                System.out.println("La contraseña no cumple los requisitos de seguridad.");
            }
        } while (!checkPassword(password));

        User newUser = new User(name, password, birthDate);
        System.out.println("Cliente registrado con éxito. ID: " + id);
        return newUser;
    }
    /**
     * Desbloquea la cuenta de un cliente.
     * @param people Lista de personas del sistema
     * @param sc Scanner para entrada de datos
     */
    public void unlockUserAccount(List<Person> people, Scanner sc) {
        System.out.println("\n--- DESBLOQUEAR CUENTA DE CLIENTE ---");
        System.out.print("DNI/NIE del cliente: ");
        String id = sc.nextLine();

        for (Person p : people) {
            if (p instanceof User && p.getId().equals(id)) { // Usamos getId()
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
        System.out.println("Cliente no encontrado.");
    }

    @Override
    public boolean checkPassword(String password) {
        String pattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}";
        return password.matches(pattern);
    }

    @Override
    public boolean checkDate(String date) {
        try {
            String[] parts = date.split("/");
            if (parts.length != 3) return false;

            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);
            int currentYear = Year.now().getValue();

            if (year < 1900 || year > currentYear) return false;
            if (month < 1 || month > 12) return false;

            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) {
                daysInMonth[1] = 29;
            }

            return day >= 1 && day <= daysInMonth[month - 1];
        } catch (Exception e) {
            return false;
        }
    }
    /**
     * IMPLEMENTACIÓN DE getId() - NUEVO MÉTODO
     * @return Identificador del empleado (su ID numérico como string)
     */
    @Override
    public String getId() {
        return "EMP" + employeeId; // Formato: EMP1, EMP2, etc.
    }

    @Override
    public String toString() {
        return String.format("Empleado: %s (ID: EMP%d)", name, employeeId);
    }
    // ===== MÉTODOS DE DESBLOQUEO =====

}

