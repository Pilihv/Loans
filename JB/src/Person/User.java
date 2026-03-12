package Person;

import Account.*;
import PrestamosHipotecarios.Hipoteca;
import Store.Compra;

import java.io.Serializable;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Representa a un cliente del banco (usuario final).
 * Posee una lista de cuentas bancarias y números de teléfono frecuentes.
 *
 * @author Gemini
 * @version 2.2
 */
public class User extends Person implements Serializable {
    /** Identificador único del usuario (DNI/NIE). */
    private String id = "";

    /** Identificador para las compras */
    private int idCliente = 0;

    /** Email del cliente de compras */
    private String email = "";

    /** Teléfono del cliente de compras */
    private String telefono = "";

    /** LISTA DE LA COMPRA DEL CLIENTE */
    private List<Compra> compras = new ArrayList<>();

    /** Lista de cuentas bancarias asociadas al usuario. */
    private ArrayList<BankAccount> bankAccounts = new ArrayList<>();

    /** Lista de números de teléfono frecuentes para recargas. */
    private List<String> frequentPhoneNumbers = new ArrayList<>();

    /** Lista para las hipotecas
     */
    private List<Hipoteca> hipotecas;

    /**
     * Constructor básico para registrar un cliente sin datos de tienda.
     * Los campos de tienda se inicializan con valores por defecto (idCliente=0,
     * email vacío, teléfono vacío). Las listas se crean vacías.
     *
     * @param name      Nombre completo del usuario.
     * @param password  Contraseña (debe cumplir requisitos de seguridad).
     * @param birthDate Fecha de nacimiento en formato DD/MM/AAAA.
     * @param id        Identificador único (ej. "U1234567").
     */
    public User(String name, String password, String birthDate, String id, String nombreCliente, String nifClienteHipoteca) {
        super(name, password, birthDate);
        this.id = id;
        this.active = true;
        this.bankAccounts = new ArrayList<>();
        this.frequentPhoneNumbers = new ArrayList<>();
        this.compras = new ArrayList<>();
        this.hipotecas = new ArrayList<>();
        // Datos de tienda por defecto
        this.idCliente = 0;
        this.email = "";
        this.telefono = "";

    }

    /**
     * Constructor para crear un nuevo usuario.
     * @param name Nombre completo del usuario.
     * @param password Contraseña de acceso (debe cumplir requisitos de seguridad).
     * @param birthDate Fecha de nacimiento en formato DD/MM/AAAA.
     * @param id Identificación personal única.
     * @param idCliente Identificación para las compras
     * @param email Correo del cliente de compras
     * @param telefono del cliente de compras
     */
    public User(String name, String password, String birthDate, String id, int idCliente, String email, String telefono) {
        super(name, password, birthDate);
        this.active = true;
        this.id = id;
        this.idCliente = idCliente;
        this.email = email;
        this.telefono = telefono;
        this.frequentPhoneNumbers = new ArrayList<>();
        this.compras = new ArrayList<>();
    }

    public User(String name, String password, String birthDate) {
        super(name, password, birthDate);
    }

    /**
     * Añade un número de teléfono a la lista de números frecuentes.
     * @param number Número de teléfono a añadir.
     */
    public void addFrequentNumber(String number) {
        if (number != null && !number.trim().isEmpty() && !frequentPhoneNumbers.contains(number)) {
            frequentPhoneNumbers.add(number);
        }
    }

    /**
     * Obtiene la lista de números frecuentes del usuario.
     * @return Lista de números de teléfono frecuentes.
     */
    public List<String> getFrequentNumbers() {
        return new ArrayList<>(frequentPhoneNumbers); // Retorna copia para proteger encapsulamiento
    }

    /**
     * Verifica si el usuario tiene números frecuentes registrados.
     * @return true si tiene números frecuentes, false en caso contrario.
     */
    public boolean hasFrequentNumbers() {
        return frequentPhoneNumbers != null && !frequentPhoneNumbers.isEmpty();
    }

    /**
     * Elimina un número frecuente de la lista.
     * @param index Índice del número a eliminar (basado en 1).
     * @return true si se eliminó correctamente, false si el índice es inválido.
     */
    public boolean removeFrequentNumber(int index) {
        if (index >= 1 && index <= frequentPhoneNumbers.size()) {
            frequentPhoneNumbers.remove(index - 1);
            return true;
        }
        return false;
    }

    /**
     * Muestra los números frecuentes del usuario con formato numerado.
     */
    public void displayFrequentNumbers() {
        if (!hasFrequentNumbers()) {
            System.out.println("No hay números frecuentes registrados.");
            return;
        }

        System.out.println("\n--- NÚMEROS FRECUENTES ---");
        for (int i = 0; i < frequentPhoneNumbers.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, frequentPhoneNumbers.get(i));
        }
    }

    /**
     * Obtiene un número frecuente por su índice.
     * @param index Índice del número (basado en 1).
     * @return El número solicitado o null si el índice es inválido.
     */
    public String getFrequentNumberByIndex(int index) {
        if (index >= 1 && index <= frequentPhoneNumbers.size()) {
            return frequentPhoneNumbers.get(index - 1);
        }
        return null;
    }

    /**
     * Verifica si el usuario tiene deudas graves (más de 1 mes sin pagar).
     * Este método es utilizado por el sistema para bloquear operaciones de débito.
     * @return true si el usuario tiene una deuda persistente; false en caso contrario.
     */
    public boolean hasDelinquentDebt() {
        for (BankAccount acc : bankAccounts) {
            if (acc instanceof StandardCreditAccount) {
                StandardCreditAccount creditAcc = (StandardCreditAccount) acc;
                // Si lleva 2 meses o más sin saldar la deuda, se considera moroso grave
                if (creditAcc.getMonthsInDebt() >= 2) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Valida que la fecha de nacimiento sea real y el usuario no sea del futuro.
     * Comprueba también años bisiestos para el mes de febrero.
     * @param date Fecha en formato String DD/MM/AAAA.
     * @return true si la fecha es válida; false si el formato o los días son incorrectos.
     */
    @Override
    public boolean checkDate(String date) {
        try {
            String[] parts = date.split("/");
            if (parts.length != 3) return false;

            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);
            int currentYear = Year.now().getValue();

            // Validaciones básicas de rango
            if (year < 1900 || year > currentYear) return false;
            if (month < 1 || month > 12) return false;

            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

            // Verificación de año bisiesto
            if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) {
                daysInMonth[1] = 29;
            }

            return day >= 1 && day <= daysInMonth[month - 1];
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Método para añadir una Hipoteca al Cliente
     */
    public void addHipoteca(Hipoteca hipoteca) {
        if (!this.hipotecas.contains(hipoteca)) {
            this.hipotecas.add(hipoteca);
        }
    }

    /**
     * Valida la fortaleza de la contraseña mediante una expresión regular.
     * Requisitos: 8+ caracteres, una mayúscula, una minúscula, un número y un símbolo.
     * @param password La contraseña a validar.
     * @return true si cumple los requisitos de seguridad; false en caso contrario.
     */
    @Override
    public boolean checkPassword(String password) {
        // Explicación del patrón:
        // (?=.*[0-9]) -> Al menos un número
        // (?=.*[a-z]) -> Al menos una minúscula
        // (?=.*[A-Z]) -> Al menos una mayúscula
        // (?=.*[@#$%^&+=]) -> Al menos un carácter especial
        // .{8,} -> Mínimo 8 caracteres
        String pattern = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}";
        return password.matches(pattern);
    }

    /**
     * Representación en String del usuario.
     * @return Información básica del usuario.
     */
    @Override
    public String toString() {
        return String.format("Usuario: %s (ID: %s) - Números frecuentes: %d",
                name, id, frequentPhoneNumbers.size());
    }

    // Getters y setters
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public List<BankAccount> getBankAccounts() { return bankAccounts;}
    public String getId(){ return id;}
    public List<Hipoteca> getHipotecas() { return new ArrayList<>(hipotecas); }

    /**
     * Método de agregación al carrito de la compra
     */
    public void agregarCompra(Compra compra) { compras.add(compra); }

    public List<Compra> obtenerCompras() {
        if (compras == null) compras = new ArrayList<>();
        return new ArrayList<>(compras); // devuelve copia para evitar modificaciones externas
    }
}