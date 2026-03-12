package Account;

/**
 * Interfaz que define las operaciones bancarias básicas.
 * Todas las cuentas deben implementar estos métodos.
 *
 * @author Scrum5
 * @version 4.1
 */

interface Accounting {
    /**
     * Deposita una cantidad en la cuenta.
     * @param amount Cantidad a depositar (debe ser positiva).
     */
    void deposit(double amount);
    /**
     * Retira una cantidad de la cuenta (si hay saldo suficiente).
     * @param amount Cantidad a retirar.
     */
    void withdraw(double amount);
    /**
     * Transfiere una cantidad a otra cuenta.
     * @param amount Cantidad a transferir.
     * @param account Cuenta destino.
     */
    void transfer(double amount, BankAccount account);
    /**
     * Realiza una recarga de teléfono móvil desde la cuenta.
     * @param amount Cantidad a recargar.
     * @param phoneNumber Número de teléfono destino.
     */
    void rechargeSIM(double amount, String phoneNumber);
}