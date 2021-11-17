package net.hypixel.network.master.goliath;

import net.hypixel.goliath.GoliathAccount;
import net.hypixel.network.master.MasterControl;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GoliathAccountManager {
    private final Map<String, GoliathAccount> usernameToAccount = new ConcurrentHashMap<>();

    public void loadAccounts() {
        usernameToAccount.clear();
        List<GoliathAccount> accountList = MasterControl.getInstance().database.database.getGoliathAccounts();
        for (GoliathAccount account : accountList) {
            usernameToAccount.put(account.getUsername(), account);
        }
    }

    /**
     * Registers the given account in the database.
     *
     * @param account the account to register
     * @return true if the account was successfully registered, false otherwise
     */
    public boolean register(GoliathAccount account) {
        if (account.getUsername().length() > 32) return false;
        // Enforce password length limit in frontend.
        GoliathAccount result = usernameToAccount.putIfAbsent(account.getUsername(), account);
        // Save if successful.
        if (result == null) {
            // Upsert in database.
            MasterControl.getInstance().database.database.upsertGoliathAccount(account);
            return true;
        }
        return false;
    }

    /**
     * Deletes the user account with the specified username.
      */
    public void deleteAccount(GoliathAccount account) {
        usernameToAccount.remove(account.getUsername());
        MasterControl.getInstance().database.database.removeGoliathAccount(account);
    }

    /**
     * Logs in a user.
     *
     * @param username The username of the user to log in. May not exceed 32 characters in length.
     * @param password The password of the user to log in. May not exceed 64 characters in length.
     * @return True if the user was successfully logged in, false otherwise.
     */
    public boolean login(String username, String password) {

        if (username.length() > 32) {
            return false;
        }
        if (password.length() > 64) {
            return false;
        }

        GoliathAccount account = usernameToAccount.get(username);
        if (account == null) {
            return false;
        }
        return account.isPasswordCorrect(password);
    }

    public GoliathAccount getAccount(String username) {
        return usernameToAccount.get(username);
    }

    public Collection<GoliathAccount> getAccounts() {
        return usernameToAccount.values();
    }
}
