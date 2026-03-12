package Account;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase que representa un movimiento/transacción bancaria.
 * Incluye información sobre la operación realizada: tipo, importe,
 * saldo posterior, fecha, descripción y cuenta destino.
 *
 * @author Scrum5
 * @version 4.1
 */
public class Movement implements Serializable {
    private static final long serialVersionUID = 1L;  // Añadido para consistencia en serialización
    private String type = ""; // Tipo: Deposit, withdraw, transfer, recharge
    private double monto = 0.0; // Importe de la operación
    private double balanceAfter = 0.0; // Saldo después de la operación
    private LocalDateTime timestamp; // Fecha y hora de la operación
    private String description = ""; // Descripción adicional
    private String targetAccount = ""; // Cuenta destino (para transferencias)

    // Formato para mostrar la fecha
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

    /**
     * Constructor de la clase de histórico de movimientos
     */
    public Movement(String type, double monto,double balanceAfter,String description, String targetAccount) {
        this.type = type;
        this.monto = monto;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now();
        this.description = description;
        this.targetAccount = targetAccount;
    }

    // Getters
    public String getType() { return type; }
    public double getMonto() { return monto; }
    public double getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }
    public String getTargetAccount() { return targetAccount; }

    /**
     * Devuelve una representación formateada del movimiento para mostrar al usuario
     */
    @Override
    public String toString() {
        String formattedTime = timestamp.format(FORMATTER);
        String sign = (type.equals("Deposit") || type.equals("Transfer")) ? "+" : "-";
        StringBuilder sb = new StringBuilder();
        sb.append(formattedTime)
                .append(" | ")
                .append(String.format("%-15s", type))
                .append(" | ")
                .append(sign)
                .append(String.format("%8.2f€", Math.abs(monto)))
                .append(" | ")
                .append(String.format("Saldo: %10.2f€", balanceAfter));
        if (description != null && !description.isEmpty()){
            sb.append(" | ").append(description);
        }

        if (targetAccount != null && !targetAccount.isEmpty()){
            sb.append(" | Destino: ").append(targetAccount);
        }
        return sb.toString();
    }

    /**
     * Obtenemos el tipo de movimiento traducido.
     *
     * Traducción extendida para soportar el sistema de deudas y tarjetas.
     */
    public String getTypeTranslated() {
        return switch (type) {
            case "DEPOSIT", "CREDIT_DEPOSIT" -> "Abono/Ingreso";
            case "WITHDRAW", "CREDIT_WITHDRAW" -> "Retirada/Cargo";
            case "TRANSFER_OUT" -> "Transferencia enviada";
            case "TRANSFER_IN" -> "Transferencia recibida";
            case "SIM_RECHARGE" -> "Recarga móvil";
            case "CARD_PAYMENT" -> "Pago con tarjeta";
            default -> type;
        };
    }
}