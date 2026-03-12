package Insurances;

import Person.Person;
import java.util.*;
import java.io.*;

/**
 * Gestor de seguros del banco.
 * Proporciona funcionalidades para administrar todos los seguros contratados.
 */
public class InsuranceManager {
    private List<Insurance> insurances;
    private Map<String, List<Insurance>> insurancesByPerson;

    public InsuranceManager() {
        this.insurances = new ArrayList<>();
        this.insurancesByPerson = new HashMap<>();
    }

    /**
     * Añade un nuevo seguro al sistema.
     * @param insurance Seguro a añadir
     */
    public void addInsurance(Insurance insurance) {
        insurances.add(insurance);

        String personId = insurance.getPolicyHolder().getId();
        insurancesByPerson.computeIfAbsent(personId, k -> new ArrayList<>()).add(insurance);
    }

    /**
     * Busca seguros por titular.
     * @param person Titular del seguro
     * @return Lista de seguros del titular
     */
    public List<Insurance> getInsurancesByPerson(Person person) {
        return insurancesByPerson.getOrDefault(person.getId(), new ArrayList<>());
    }

    /**
     * Busca un seguro por numero de poliza.
     * @param policyNumber Numero de poliza
     * @return Seguro encontrado o null
     */
    public Insurance findInsurance(String policyNumber) {
        return insurances.stream()
                .filter(i -> i.getPolicyNumber().equals(policyNumber))
                .findFirst()
                .orElse(null);
    }

    /**
     * Cancela un seguro.
     * @param policyNumber Numero de poliza
     */
    public void cancelInsurance(String policyNumber) {
        Insurance insurance = findInsurance(policyNumber);
        if (insurance != null) {
            insurance.cancel();
        }
    }

    /**
     * Obtiene todos los seguros activos.
     * @return Lista de seguros activos
     */
    public List<Insurance> getActiveInsurances() {
        return insurances.stream()
                .filter(Insurance::isActive)
                .toList();
    }

    /**
     * Calcula el total de primas anuales de todos los seguros activos.
     * @return Total de primas anuales
     */
    public double getTotalAnnualPremiums() {
        return getActiveInsurances().stream()
                .mapToDouble(Insurance::getAnnualPremium)
                .sum();
    }

    /**
     * Guarda los datos de seguros en un archivo.
     * @param filename Nombre del archivo
     */
    public void saveToFile(String filename) {
        try {
            // Crear directorio Data si no existe
            File dataDir = new File("Data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream("Data/" + filename))) {
                oos.writeObject(insurances);
                System.out.println("Seguros guardados correctamente.");
            }
        } catch (IOException e) {
            System.err.println("Error guardando seguros: " + e.getMessage());
        }
    }

    /**
     * Carga los datos de seguros desde un archivo.
     * @param filename Nombre del archivo
     */
    @SuppressWarnings("unchecked")
    public void loadFromFile(String filename) {
        File file = new File("Data/" + filename);
        if (!file.exists()) {
            System.out.println("No se encontraron seguros guardados. Creando nuevo archivo...");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(file))) {
            insurances = (List<Insurance>) ois.readObject();
            rebuildIndex();
            System.out.println("Seguros cargados correctamente.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error cargando seguros: " + e.getMessage());
            insurances = new ArrayList<>();
        }
    }

    /**
     * Reconstruye el indice de seguros por persona.
     */
    private void rebuildIndex() {
        insurancesByPerson.clear();
        for (Insurance insurance : insurances) {
            String personId = insurance.getPolicyHolder().getId();
            insurancesByPerson.computeIfAbsent(personId, k -> new ArrayList<>())
                    .add(insurance);
        }
    }

    /**
     * Obtiene todos los seguros del sistema.
     * @return Lista completa de seguros
     */
    public List<Insurance> getAllInsurances() {
        return new ArrayList<>(insurances);
    }
}