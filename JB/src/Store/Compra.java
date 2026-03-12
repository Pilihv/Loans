package Store;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Compra implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idCompra = 0;
    private int idCliente = 0;
    private List<Producto> productos;
    private LocalDateTime fecha;
    private double total = 0.0;
    private boolean financiada;
    private int numeroPlazos = 0;
    private double importePorPlazo = 0.0;
    private int plazosPagados = 0;
    private boolean pagadoCompletamente;

    // Constructores existentes...
    public Compra(int idCompra, int idCliente, List<Producto> productos, double total) {
        this.idCompra = idCompra;
        this.idCliente = idCliente;
        this.productos = new ArrayList<>(productos);
        this.fecha = LocalDateTime.now();
        this.total = total;
        this.financiada = false;
        this.numeroPlazos = 0;
        this.importePorPlazo = 0;
        this.plazosPagados = 0;
        this.pagadoCompletamente = false;
    }

    public Compra(int idCompra, int idCliente, List<Producto> productos,
                  double total, int numeroPlazos) {
        this.idCompra = idCompra;
        this.idCliente = idCliente;
        this.productos = new ArrayList<>(productos);
        this.fecha = LocalDateTime.now();
        this.total = total;
        this.financiada = true;
        this.numeroPlazos = numeroPlazos;
        this.importePorPlazo = total / numeroPlazos;
        this.plazosPagados = 0;
        this.pagadoCompletamente = false;
    }

    /**
     * Registra el pago de un plazo (solo para compras financiadas).
     * @return true si se pagó el plazo, false si ya estaba completamente pagada o no es financiada
     */
    public boolean pagarPlazo() {
        if (!financiada || pagadoCompletamente) return false; // Si distinto de financiada o pagado completamente
        plazosPagados++; // Entonces sumar plazos al mes
        if (plazosPagados >= numeroPlazos) pagadoCompletamente = true; // Si plazos pagados es mayor o igual a numero de plazos
        return true; //entonces lo has pagado y retorna verdadero
    }

    /**
     * Marca la compra como pagada completamente (para compras al contado).
     */
    public void marcarComoPagada() { this.pagadoCompletamente = true;}

    /**
     * Indica si la compra tiene algún plazo pendiente de pago.
     */
    public boolean tienePlazoPendiente() { return financiada && !pagadoCompletamente;}

    /**
     * Obtiene el importe del próximo plazo a pagar.
     */
    public double getProximoPlazo() {
        if (!tienePlazoPendiente()) return 0;
        return importePorPlazo;
    }

    // Resto de getters y métodos existentes...
    public String getEstadoPago() {
        if (pagadoCompletamente) {
            return "Pagado completamente";
        }
        if (financiada) {
            return String.format("Financiada: %d/%d plazos pagados (%.2f€/plazo)",
                    plazosPagados, numeroPlazos, importePorPlazo);
        } else {
            return "Pendiente de pago";
        }
    }

    public double getImportePendiente() {
        if (pagadoCompletamente) {
            return 0;
        }
        if (financiada) {
            return (numeroPlazos - plazosPagados) * importePorPlazo;
        } else {
            return total;
        }
    }

    // Getters y setters
    public int getIdCompra() { return idCompra; }
    public int getIdCliente() { return idCliente; }
    public List<Producto> getProductos() { return new ArrayList<>(productos); }
    public LocalDateTime getFecha() { return fecha; }
    public double getTotal() { return total; }
    public boolean isFinanciada() { return financiada; }
    public int getNumeroPlazos() { return numeroPlazos; }
    public double getImportePorPlazo() { return importePorPlazo; }
    public int getPlazosPagados() { return plazosPagados; }
    public boolean isPagadoCompletamente() { return pagadoCompletamente; }

    public String getFechaFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return fecha.format(formatter);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Compra #%d - %s - Total: %.2f€%n",
                idCompra, getFechaFormateada(), total));
        sb.append("Productos:\n");
        for (Producto p : productos) {
            sb.append("  - ").append(p.getNombre()).append("\n");
        }
        sb.append("Estado: ").append(getEstadoPago());
        return sb.toString();
    }
}