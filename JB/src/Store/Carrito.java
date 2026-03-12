package Store;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa el carrito de compras de un cliente.
 * Permite agregar, eliminar productos y calcular totales.
 *
 * @author Scrum5
 * @version 1.0
 */
public class Carrito implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<Integer, ItemCarrito> items;

    public Carrito() { this.items = new HashMap<>();}

    /**
     * Agrega un producto al carrito (o incrementa cantidad si ya existe).
     */
    public void agregarProducto(Producto producto, int cantidad) {
        if (cantidad <= 0) return;
        if (cantidad > producto.getStock()) {
            System.out.println("No hay suficiente stock. Stock disponible: " + producto.getStock());
            return;
        }

        int id = producto.getCodigo();
        if (items.containsKey(id)) {
            ItemCarrito item = items.get(id);
            if (item.getCantidad() + cantidad <= producto.getStock()) {
                item.setCantidad(item.getCantidad() + cantidad);
            } else {
                System.out.println("No puedes agregar más de " + producto.getStock() + " unidades.");
            }
        } else {
            items.put(id, new ItemCarrito(producto, cantidad));
        }
    }

    /**
     * Elimina un producto del carrito.
     */
    public void eliminarProducto(int idProducto) { items.remove(idProducto);}

    /**
     * Modifica la cantidad de un producto en el carrito.
     */
    public void modificarCantidad(int idProducto, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarProducto(idProducto);
            return;
        }

        ItemCarrito item = items.get(idProducto);
        if (item != null) {
            if (nuevaCantidad <= item.getProducto().getStock()) {
                item.setCantidad(nuevaCantidad);
            } else {
                System.out.println("Stock insuficiente. Stock disponible: " + item.getProducto().getStock());
            }
        }
    }

    /**
     * Calcula el total del carrito.
     */
    public double getTotal() {
        return items.values().stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
    }

    /**
     * Verifica si el carrito está vacío.
     */
    public boolean estaVacio() { return items.isEmpty();}

    /**
     * Obtiene la lista de items del carrito.
     */
    public List<ItemCarrito> getItems() { return new ArrayList<>(items.values());}

    /**
     * Vacía el carrito.
     */
    public void vaciar() { items.clear();}

    /**
     * Obtiene el número de items diferentes.
     */
    public int getNumeroItems() { return items.size();}

    /**
     * Clase interna para representar un item del carrito.
     */
    public static class ItemCarrito implements Serializable {
        private static final long serialVersionUID = 1L;

        private Producto producto;
        private int cantidad;

        public ItemCarrito(Producto producto, int cantidad) {
            this.producto = producto;
            this.cantidad = cantidad;
        }

        public Producto getProducto() { return producto; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }

        public double getSubtotal() {
            return producto.getPrecio() * cantidad;
        }

        @Override
        public String toString() {
            return String.format("%d x %s = %.2f€",
                    cantidad, producto.getNombre(), getSubtotal());
        }
    }
}
