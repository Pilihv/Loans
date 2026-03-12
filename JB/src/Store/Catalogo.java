package Store;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Catálogo de productos de la tienda (implementado como singleton).
 * Contiene todos los productos disponibles y permite filtrarlos.
 *
 * @author Scrum5
 * @version 1.0
 */
public class Catalogo implements Serializable {
    private static final long serialVersionUID = 1L;

    private static Catalogo instancia;
    private List<Producto> productos;
    private int siguienteIdProducto = 1;

    /**
     * Constructor privado para singleton.
     * Inicializa el catálogo con productos de ejemplo.
     */
    private Catalogo() {
        productos = new ArrayList<>();
        inicializarProductos();
    }

    /**
     * Obtiene la única instancia del catálogo.
     */
    public static synchronized Catalogo getInstancia() {
        if (instancia == null) {
            instancia = new Catalogo();
        }
        return instancia;
    }

    /**
     * Inicializa el catálogo con productos de ejemplo.
     */
    private void inicializarProductos() {
        // Tecnología
        productos.add(new Producto(siguienteIdProducto++, "iphone 15",
                "Smartphone Apple con cámara de 48MP", 999.99, Categoria.TECNOLOGIA, 10, false));
        productos.add(new Producto(siguienteIdProducto++, "PlayStation 5",
                "Consola Sony con mando DualSense", 549.99, Categoria.TECNOLOGIA, 5, false));
        productos.add(new Producto(siguienteIdProducto++, "Auriculares Sony WH-1000XM5",
                "Auriculares inalámbricos con cancelación de ruido", 299.99, Categoria.TECNOLOGIA, 15, false));

        // Hogar
        productos.add(new Producto(siguienteIdProducto++, "Lavadora Samsung",
                "Carga frontal 8Kg", 450.00, Categoria.HOGAR, 3,false));
        productos.add(new Producto(siguienteIdProducto++, "Robot aspirador Roomba",
                "Aspirador automático con mapeo", 299.99, Categoria.HOGAR, 7, false));
        productos.add(new Producto(siguienteIdProducto++, "Juego de sartenes",
                "Antiadherente 3 piezas", 89.99, Categoria.HOGAR, 20, false));

        // Movilidad
        productos.add(new Producto(siguienteIdProducto++, "Patinete eléctrico Xiaomi",
                "Autonomía 30km", 399.99, Categoria.MOVILIDAD, 8, false));
        productos.add(new Producto(siguienteIdProducto++, "Bicicleta montaña",
                "21 velocidades, cuadro aluminio", 299.99, Categoria.MOVILIDAD, 4, false));

        // Outlet (reacondicionados)
        productos.add(new Producto(siguienteIdProducto++, "iPhone 13 (reacondicionado)",
                "Como nuevo, 128GB", 599.99, Categoria.OUTLET, 2, true));
        productos.add(new Producto(siguienteIdProducto++, "Tablet Samsung (reacondicionada)",
                "10 pulgadas, 64GB", 199.99, Categoria.OUTLET, 3, true));
    }

    /**
     * Obtiene todos los productos del catálogo.
     */
    public List<Producto> getTodosLosProductos() { return new ArrayList<>(productos); }

    /**
     * Obtiene productos filtrados por categoría.
     */
    public List<Producto> getProductosPorCategoria(Categoria categoria) {
        return productos.stream()
                .filter(p -> p.getCategoria() == categoria)
                .collect(Collectors.toList());
    }

    /**
     * Busca un producto por su Codigo.
     * @return Producto o null si no existe
     */
    public Producto buscarProductoPorCodigo(int codigo)
    {
        return productos.stream()
                .filter(p -> p.getCodigo() == codigo)
                .findFirst()
                .orElse(null);
    }
    /**
     * Busca productos por nombre (búsqueda parcial, case insensitive).
     */
    public List<Producto> buscarProductosPorNombre(String nombre) {
        String busqueda = nombre.toLowerCase();
        return productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(busqueda))
                .collect(Collectors.toList());
    }

    /**
     * Actualiza el stock de un producto después de una compra.
     */
    public boolean reducirStock(int codigoProducto, int cantidad) {
        Producto p = buscarProductoPorCodigo(codigoProducto);
        if (p != null && p.getStock() >= cantidad) {
            p.setStock(p.getStock() - cantidad);
            return true;
        }
        return false;
    }
}



