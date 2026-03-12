package Store;

import jdk.jfr.Category;

import javax.print.DocFlavor;
import java.io.Serializable;

/**
 * Representa un producto disponible en la tienda.
 * Contiene información básica como nombre, precio, categoría y stock.
 *
 * @author Scrum5
 * @version 1.0
 */
public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;
    private int codigo = 0;
    private String nombre = "";
    private String descripcion = "";
    private double precio = 0.0;
    private Categoria categoria;
    private int stock = 0;
    private boolean reacondicionado;

    /**
     * Constructor para crear un nuevo producto.
     *
     * @param codigo Identificador único del producto
     * @param nombre Nombre del producto
     * @param descripcion Descripción detallada
     * @param precio Precio en euros
     * @param categoria Categoría del producto
     * @param stock Cantidad disponible
     * @param reacondicionado true si es producto reacondicionado (outlet)
     */
    public Producto(int codigo, String nombre, String descripcion, double precio,
                    Categoria categoria, int stock, boolean reacondicionado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.categoria = categoria;
        this.stock = stock;
        this.reacondicionado = reacondicionado;
    }

    // Getters y setters
    public int getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public double getPrecio() { return precio; }
    public Categoria getCategoria() { return categoria; }
    public int getStock() { return stock; }
    public boolean isReacondicionado() { return reacondicionado; }

    public void setStock(int stock) { this.stock = stock; }

    /**
     * Devuelve el precio con formato de moneda.
     * @return Precio formateado (ej: 299,99€)
     */
    public String getPrecioFormateado() {
        return String.format("%.2f€", precio);
    }
    @Override
    public String toString() {
        String tipo = reacondicionado ? "[OUTLET]" : "";
        return String.format("%s%s - %s (Stock: %d) - %s", tipo, nombre,descripcion,stock, getPrecioFormateado());
    }
}
