package Service;

import Account.BankAccount;
import Account.StandardCreditAccount;
import Person.User;
import Store.*;

import java.util.List;
import java.util.Scanner;

/**
 * Servicio que gestiona las operaciones de la tienda.
 * Incluye catálogo, carrito, compras y financiación.
 *
 * @author Scrum5
 * @version 1.0
 */
public class TiendaService {
    private Catalogo catalogo;
    private Scanner sc;
    private int siguienteIdCompra = 1;

    public TiendaService(Scanner sc) {
        this.catalogo = Catalogo.getInstancia();
        this.sc = sc;
    }

    /**
     * Menú principal de la tienda para un usuario.
     */
    public void menuTienda(User usuario) {
        Carrito carrito = new Carrito();
        int opcion = 0;

        while (opcion != 7) {
            System.out.println("\n=== TIENDA JAVABANK ===");
            System.out.println("1. Ver catálogo completo");
            System.out.println("2. Ver productos por categoría");
            System.out.println("3. Buscar producto");
            System.out.println("4. Ver carrito");
            System.out.println("5. Realizar compra");
            System.out.println("6. Ver historial de compras");
            System.out.println("7. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1 -> mostrarCatalogoCompleto();
                    case 2 -> mostrarProductosPorCategoria();
                    case 3 -> buscarProductos();
                    case 4 -> gestionarCarrito(carrito);
                    case 5 -> realizarCompra(usuario, carrito);
                    case 6 -> verHistorialCompras(usuario);
                    case 7 -> System.out.println("Volviendo al menú principal...");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: Entrada no válida.");
                sc.nextLine();
            }
        }
    }

    /**
     * Muestra todos los productos del catálogo.
     */
    private void mostrarCatalogoCompleto() {
        System.out.println("\n--- CATÁLOGO COMPLETO ---");
        List<Producto> productos = catalogo.getTodosLosProductos();
        if (productos.isEmpty()) {
            System.out.println("No hay productos disponibles.");
            return;
        }

        for (Producto p : productos) {
            System.out.println(p.getCodigo() + ". " + p);
        }
    }

    /**
     * Muestra productos filtrados por categoría.
     */
    private void mostrarProductosPorCategoria() {
        System.out.println("\n--- CATEGORÍAS ---");
        Categoria[] categorias = Categoria.values();
        for (int i = 0; i < categorias.length; i++) {
            System.out.println((i + 1) + ". " + categorias[i].getNombre());
        }
        System.out.print("Seleccione categoría: ");

        try {
            int opc = sc.nextInt();
            sc.nextLine();

            if (opc >= 1 && opc <= categorias.length) {
                Categoria cat = categorias[opc - 1];
                List<Producto> productos = catalogo.getProductosPorCategoria(cat);

                System.out.println("\n--- " + cat.getNombre() + " ---");
                if (productos.isEmpty()) {
                    System.out.println("No hay productos en esta categoría.");
                } else {
                    for (Producto p : productos) {
                        System.out.println(p.getCodigo() + ". " + p);
                    }
                }
            } else {
                System.out.println("Categoría no válida.");
            }
        } catch (Exception e) {
            System.out.println("Error: Entrada no válida.");
            sc.nextLine();
        }
    }

    /**
     * Busca productos por nombre.
     */
    private void buscarProductos() {
        System.out.print("Introduzca término de búsqueda: ");
        String busqueda = sc.nextLine().trim();

        List<Producto> resultados = catalogo.buscarProductosPorNombre(busqueda);

        System.out.println("\n--- RESULTADOS DE BÚSQUEDA ---");
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron productos.");
        } else {
            for (Producto p : resultados) {
                System.out.println(p.getCodigo() + ". " + p);
            }
        }
    }

    /**
     * Gestiona el carrito de compras.
     */
    private void gestionarCarrito(Carrito carrito) {
        int opcion = 0;
        while (opcion != 4) {
            System.out.println("\n--- CARRITO DE COMPRAS ---");
            if (carrito.estaVacio()) {
                System.out.println("El carrito está vacío.");
            } else {
                for (Carrito.ItemCarrito item : carrito.getItems()) {
                    System.out.println("  " + item);
                }
                System.out.printf("TOTAL: %.2f€%n", carrito.getTotal());
            }

            System.out.println("\n1. Agregar producto");
            System.out.println("2. Eliminar producto");
            System.out.println("3. Modificar cantidad");
            System.out.println("4. Volver");
            System.out.print("Seleccione: ");

            try {
                opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1 -> agregarAlCarrito(carrito);
                    case 2 -> eliminarDelCarrito(carrito);
                    case 3 -> modificarCantidadCarrito(carrito);
                    case 4 -> System.out.println("Volviendo...");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: Entrada no válida.");
                sc.nextLine();
            }
        }
    }

    /**
     * Agrega un producto al carrito.
     */
    private void agregarAlCarrito(Carrito carrito) {
        System.out.print("ID del producto: ");
        try {
            int codigo = sc.nextInt();
            sc.nextLine();

            Producto p = catalogo.buscarProductoPorCodigo(codigo);
            if (p == null) {
                System.out.println("Producto no encontrado.");
                return;
            }

            System.out.print("Cantidad: ");
            int cantidad = sc.nextInt();
            sc.nextLine();

            carrito.agregarProducto(p, cantidad);
            System.out.println("Producto agregado al carrito.");

        } catch (Exception e) {
            System.out.println("Error: Entrada no válida.");
            sc.nextLine();
        }
    }

    /**
     * Elimina un producto del carrito.
     */
    private void eliminarDelCarrito(Carrito carrito) {
        if (carrito.estaVacio()) {
            System.out.println("El carrito está vacío.");
            return;
        }

        System.out.print("ID del producto a eliminar: ");
        try {
            int codigo = sc.nextInt();
            sc.nextLine();

            carrito.eliminarProducto(codigo);
            System.out.println("Producto eliminado (si estaba en el carrito).");

        } catch (Exception e) {
            System.out.println("Error: Entrada no válida.");
            sc.nextLine();
        }
    }

    /**
     * Modifica la cantidad de un producto en el carrito.
     */
    private void modificarCantidadCarrito(Carrito carrito) {
        if (carrito.estaVacio()) {
            System.out.println("El carrito está vacío.");
            return;
        }

        System.out.print("ID del producto: ");
        try {
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Nueva cantidad: ");
            int cantidad = sc.nextInt();
            sc.nextLine();

            carrito.modificarCantidad(id, cantidad);
            System.out.println("Cantidad modificada.");

        } catch (Exception e) {
            System.out.println("Error: Entrada no válida.");
            sc.nextLine();
        }
    }

    /**
     * Procesa la compra del carrito.
     */
    private void realizarCompra(User usuario, Carrito carrito) {
        if (carrito.estaVacio()) {
            System.out.println("El carrito está vacío. Agregue productos antes de comprar.");
            return;
        }

        System.out.println("\n=== FINALIZAR COMPRA ===");
        System.out.printf("Total a pagar: %.2f€%n", carrito.getTotal());

        // Mostrar cuentas del usuario
        if (usuario.getBankAccounts().isEmpty()) {
            System.out.println("No tiene cuentas bancarias. No puede realizar la compra.");
            return;
        }

        System.out.println("\nSeleccione cuenta para el pago:");
        for (int i = 0; i < usuario.getBankAccounts().size(); i++) {
            BankAccount acc = usuario.getBankAccounts().get(i);
            System.out.println((i + 1) + ". " + acc.accountAlias + " (Saldo: " +
                    String.format("%.2f", acc.getBalance()) + "€)");
        }

        try {
            System.out.print("Opción: ");
            int opcCuenta = sc.nextInt();
            sc.nextLine();

            if (opcCuenta < 1 || opcCuenta > usuario.getBankAccounts().size()) {
                System.out.println("Cuenta no válida.");
                return;
            }

            BankAccount cuentaSeleccionada = usuario.getBankAccounts().get(opcCuenta - 1);
            double total = carrito.getTotal();

            // Verificar saldo suficiente
            if (cuentaSeleccionada.getBalance() < total) {
                System.out.println("Saldo insuficiente en la cuenta seleccionada.");

                // Ofrecer financiación si es cuenta de crédito
                if (cuentaSeleccionada instanceof StandardCreditAccount) {
                    System.out.print("¿Desea financiar la compra? (S/N): ");
                    String finan = sc.nextLine().trim();
                    if (finan.equalsIgnoreCase("S")) {
                        procesarFinanciacion(usuario, carrito, (StandardCreditAccount) cuentaSeleccionada);
                        return;
                    }
                }
                return;
            }

            // Pago al contado
            System.out.print("¿Confirmar compra? (S/N): ");
            String confirmar = sc.nextLine().trim();

            if (confirmar.equalsIgnoreCase("S")) {
                // Descontar de la cuenta
                cuentaSeleccionada.withdraw(total);

                // Crear registro de compra
                Compra compra = new Compra(siguienteIdCompra++, usuario.getIdCliente(),
                        obtenerProductosDelCarrito(carrito), total);
                compra.marcarComoPagada();

                // Actualizar stock
                actualizarStock(carrito);

                // Añadir a historial del usuario
                usuario.agregarCompra(compra);

                // Vaciar carrito
                carrito.vaciar();

                System.out.println("¡Compra realizada con éxito!");
            } else {
                System.out.println("Compra cancelada.");
            }

        } catch (Exception e) {
            System.out.println("Error al procesar la compra.");
            sc.nextLine();
        }
    }

    /**
     * Procesa una compra financiada.
     */
    private void procesarFinanciacion(User usuario, Carrito carrito, StandardCreditAccount cuentaCredito) {
        System.out.println("\n--- FINANCIACIÓN ---");
        System.out.println("Puede financiar su compra sin intereses.");
        System.out.print("Número de plazos (3, 6, 12): ");

        try {
            int plazos = sc.nextInt();
            sc.nextLine();

            if (plazos != 3 && plazos != 6 && plazos != 12) {
                System.out.println("Número de plazos no válido.");
                return;
            }

            double total = carrito.getTotal();
            double importePorPlazo = total / plazos;

            System.out.printf("Total: %.2f€ en %d plazos de %.2f€%n", total, plazos, importePorPlazo);
            System.out.print("¿Confirmar financiación? (S/N): ");

            String confirmar = sc.nextLine().trim();
            if (confirmar.equalsIgnoreCase("S")) {
                // Verificar límite de crédito
                if (cuentaCredito.getBalance() - total < -cuentaCredito.getCreditLimit()) {
                    System.out.println("Límite de crédito insuficiente.");
                    return;
                }

                // Cargar primer plazo
                cuentaCredito.withdraw(importePorPlazo);

                // Crear compra financiada
                Compra compra = new Compra(siguienteIdCompra++, usuario.getIdCliente(),
                        obtenerProductosDelCarrito(carrito), total, plazos);
                compra.pagarPlazo(); // Primer plazo pagado

                // Actualizar stock
                actualizarStock(carrito);

                // Añadir a historial
                usuario.agregarCompra(compra);

                // Vaciar carrito
                carrito.vaciar();

                System.out.println("¡Compra financiada realizada con éxito!");
                System.out.println("Se ha cargado el primer plazo de " +
                        String.format("%.2f", importePorPlazo) + "€");
            } else {
                System.out.println("Financiación cancelada.");
            }

        } catch (Exception e) {
            System.out.println("Error en la financiación.");
            sc.nextLine();
        }
    }

    /**
     * Obtiene lista de productos del carrito (para guardar en compra).
     */
    private List<Producto> obtenerProductosDelCarrito(Carrito carrito) {
        List<Producto> productos = new java.util.ArrayList<>();
        for (Carrito.ItemCarrito item : carrito.getItems()) {
            for (int i = 0; i < item.getCantidad(); i++) {
                productos.add(item.getProducto());
            }
        }
        return productos;
    }

    /**
     * Actualiza el stock de los productos comprados.
     */
    private void actualizarStock(Carrito carrito) {
        for (Carrito.ItemCarrito item : carrito.getItems()) {
            catalogo.reducirStock(item.getProducto().getCodigo(), item.getCantidad());
        }
    }

    /**
     * Muestra el historial de compras del usuario.
     */
    private void verHistorialCompras(User usuario) {
        List<Compra> compras = usuario.obtenerCompras();

        System.out.println("\n=== HISTORIAL DE COMPRAS ===");
        if (compras.isEmpty()) {
            System.out.println("No ha realizado ninguna compra.");
            return;
        }

        for (Compra c : compras) {
            System.out.println(c);
            System.out.println("-----------------------------------");
        }
    }
}
