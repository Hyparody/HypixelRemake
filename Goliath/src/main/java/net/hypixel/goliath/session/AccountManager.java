package net.hypixel.goliath.session;

import net.hypixel.goliath.GoliathAccount;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AccountManager {
    public static final Map<String, GoliathAccount> accounts = new HashMap<>();
    private static final Map<UUID, String> tokenToAcc = new HashMap<>();

    public static void addAccount(String token, GoliathAccount acc) {
        String oldToken = tokenToAcc.remove(acc.getId());
        if (oldToken != null) accounts.remove(oldToken);

        accounts.put(token, acc);
        tokenToAcc.put(acc.getId(), token);
    }
}
