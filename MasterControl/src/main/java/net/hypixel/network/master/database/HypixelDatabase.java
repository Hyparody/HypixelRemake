package net.hypixel.network.master.database;

import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public abstract class HypixelDatabase {

    public abstract void init(String remote, int port);
    public abstract JsonMeta getPlayerData(UUID player);
    public abstract void upsertPlayerData(UUID player, JsonMeta meta);

    public abstract void close();
}
