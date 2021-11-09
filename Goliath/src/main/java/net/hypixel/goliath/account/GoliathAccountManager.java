package net.hypixel.goliath.account;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class GoliathAccountManager {
    private final Map<String, GoliathAccount> usernameToAccount = new ConcurrentHashMap<>();

    /**
     * Loads individual accounts from individual files in a folder.
     */
    public void loadAccounts(File folder) throws IOException {
        usernameToAccount.clear();
        for (File file : Objects.requireNonNull(folder.listFiles())) {
            try {
                GoliathAccount account = GoliathAccount.loadFromFile(file);
                usernameToAccount.put(account.getUsername(), account);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveAccounts(File folder) throws IOException {
        for (GoliathAccount account : usernameToAccount.values()) {
            account.saveToFile(getAccountFile(account.getUsername()));
        }
    }

    public File getAccountFile(String username) {
        return new File(username + ".acc");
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
            try {
                account.saveToFile(getAccountFile(account.getUsername()));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return result == null;
    }

    /**
     * Deletes the user account with the specified username.
     *
     * @param username The username of the user account to delete.
     */
    public void deleteAccount(String username) {
        usernameToAccount.remove(username);
        getAccountFile(username).delete();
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
