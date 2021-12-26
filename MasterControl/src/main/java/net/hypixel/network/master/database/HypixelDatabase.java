package net.hypixel.network.master.database;

import net.hypixel.goliath.GoliathAccount;
import net.hypixel.util.Pair;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

public abstract class HypixelDatabase {
    public abstract void init(String remote, int port);

    public abstract JsonMeta getPlayerData(UUID player);
    public abstract void upsertPlayerData(UUID player, JsonMeta meta);
    public abstract List<Pair<UUID, String>> searchPlayers(String name);

    public abstract List<GoliathAccount> getGoliathAccounts();
    public abstract void upsertGoliathAccount(GoliathAccount account);
    public abstract void removeGoliathAccount(GoliathAccount account);

    public abstract void close();
}
