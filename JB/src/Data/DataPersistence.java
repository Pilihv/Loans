package Data;

import Account.BankAccount;
import Person.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase encargada de la persistencia de datos (guardado y carga en archivos).
 * Utiliza serialización de objetos.
 *
 * @author Scrum5
 * @version 4.0
 */
public class DataPersistence {
    private static final String PERSONS_FILE = "person.dat";
    private static final String ACCOUNTS_FILE = "accounts.dat";

    public static void savePerson(List<Person> personList) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("person.dat"))) {
            PersonList container = new PersonList(personList);
            oos.writeObject(container);
            System.out.println("Datos guardados en person.dat");
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }

    }

    public static List<Person> loadPerson() {
        File file = new File("person.dat");
        if (!file.exists()) {
            System.out.println("El archivo person.dat no existe. Creare uno nuevo al guardarlo.");
            return new ArrayList<>();
        } else {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("person.dat"))) {
                PersonList container = (PersonList)ois.readObject();
                return container.getPersons();
            } catch (ClassNotFoundException | IOException e) {
                System.out.println("Error al cargar el archivo " + e.getMessage());
                return new ArrayList<>();
            }
        }
    }

    public static void saveAccounts(List<BankAccount> accounts) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("accounts.dat"))) {
            BankAccountList container = new BankAccountList(accounts);
            oos.writeObject(container);
            System.out.println("Datos de las cuentas guardados en: accounts.dat");
        } catch (IOException e) {
            System.out.println("Error al guardar el archivo de cuentas: " + e.getMessage());
        }

    }

    public static List<BankAccount> loadAccounts() {
        File file = new File("accounts.dat");
        if (!file.exists()) {
            System.out.println("El archivo accounts.dat no existe. Se crea uno nuevo.");
            return new ArrayList<>();
        } else {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                Object obj = ois.readObject();
                if (obj instanceof BankAccountList) {
                    return ((BankAccountList) obj).getAccounts();
                } else {
                    System.out.println("El archivo no contiene una BankAccountList válida");
                    return new ArrayList<>();
                }
            } catch (ClassNotFoundException | IOException e) {
                System.out.println("Error de carga de archivo de cuentas: " + e.getMessage());
                return new ArrayList<>();
            }
        }
    }

    public static void saveAllData(List<Person> people, List<BankAccount> accounts) {
        savePerson(people);
        saveAccounts(accounts);
    }

    public static DataContainer loadAllData() {
        List<Person> persons = loadPerson();
        List<BankAccount> accounts = loadAccounts();
        return new DataContainer(persons, accounts);
    }

    public static class DataContainer {
        public List<Person> people;
        public List<BankAccount> accounts;
        public DataContainer(List<Person> people, List<BankAccount> accounts) {
            this.people = people;
            this.accounts = accounts;
        }
    }
}

