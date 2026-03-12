
import Access.AccessScreen;

/**
 * Clase Main donde ponemos en funcionamiento todo el sistema
 *
 * Creando un objeto
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("*** Sistema Bancario JavaBank ***");
        AccessScreen accessScreen = new AccessScreen();
        accessScreen.menu();
        System.out.println("Aplicación cerrada. ¡Hasta pronto!");
    }
}