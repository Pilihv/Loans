package Store;

/**
 * Categorías de productos disponibles en la tienda.
 *
 * @author Scrum5
 * @version 1.0
 */
public enum Categoria {
    TECNOLOGIA("Tecnología y Electrónica"),
    HOGAR("Electrodomésticos (Grandes y pequeños) y Decoración"),
    MOVILIDAD("Patinetes, bicicletas y equipamiento deportivo"),
    OUTLET("Productos reacondicionados con precios rebajados");

    private String nombre = "";

    Categoria(String nombre){ this.nombre = nombre; }
    public String getNombre() { return nombre; }
}
