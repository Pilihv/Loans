package Person;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Clase abstracta que representa a una persona en el sistema.
 * Puede ser cliente (User) o empleado (Employee, Gerente).
 *
 * @author Scrum5
 * @version 4.0
 */
public abstract class Person implements Serializable {
    public String name = "";
    public String birthDate = "";
    public String password = "";
    public boolean active = true;

    public Person(String name, String password, String birthDate) {
        this.name = name;
        this.password = password;
        this.birthDate = birthDate;
    }

    // Métodos abstractos que deben implementar las subclases
    abstract boolean checkPassword(String password);

    abstract boolean checkDate(String date);

    /**
     * Obtiene la fecha de nacimiento como LocalDate.
     * @return Fecha de nacimiento en formato LocalDate
     */
    public LocalDate getBirthDate() {
        try {
            // Asumiendo formato DD/MM/AAAA
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return LocalDate.parse(birthDate, formatter);
        } catch (DateTimeParseException e) {
            // Si hay error, retornar fecha por defecto
            return LocalDate.of(1900, 1, 1);
        }
    }

    /**
     * Obtiene el nombre del usuario.
     * @return Nombre del usuario
     */
    public String getName() {
        return name;
    }

    /**
     * Obtiene el ID/DNI del usuario.
     * Las subclases deben implementar este método.
     * @return Identificador del usuario
     */
    public abstract String getId();
}
