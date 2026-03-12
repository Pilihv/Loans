package Data;

import Account.BankAccount;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Contenedor serializable para listas de cuentas bancarias.
 * Se usa para guardar y cargar datos en archivos.
 *
 * @author Scrum5
 * @version 4.0
 */
public class BankAccountList implements Serializable {
    private List<BankAccount> accounts;

    public BankAccountList() {
        this.accounts = new ArrayList<>();
    }

    public BankAccountList(List<BankAccount> accounts) {
        this.accounts = (accounts != null ? accounts : new ArrayList<>());
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<BankAccount> accounts) {
        this.accounts = (accounts != null ? accounts : new ArrayList<>());
    }

    public void addAccount(BankAccount account) {
        this.accounts.add(account);
    }
}
