package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Superclass for ManagedParty and possibly CachedParty in the future
 */
public abstract class Party {
    public Set<PartyMember> players = new HashSet<>();
    private ReentrantLock lock = new ReentrantLock(true);

    public ReentrantLock getLock() {
        return lock;
    }

    public List<PartyMember> getPlayers() {
        lock.lock();
        try {
            return new ArrayList<>(players);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Add a player to this net.hypixel.network.master.party.
     */
    public abstract void addPlayer(PartyMember player);
    /**
     * Remove a player from this party.
     */
    public abstract void removePlayer(PartyMember player);

    public abstract UUID getId();

    public abstract JsonMeta toJsonMeta();

    public byte[] serializePlayers() {
        GravSerializer serializer = new GravSerializer();
        List<PartyMember> list = getPlayers();
        serializer.writeInt(list.size());
        for (PartyMember player : list) {
            serializer.writeUUID(player.id);
            serializer.writeString(player.name);
        }
        return serializer.toByteArray();
    }

    public static List<PartyMember> deserializePlayers(byte[] serialized) {
        GravSerializer serializer = new GravSerializer(serialized);
        int am = serializer.readInt();
        List<PartyMember> list = new ArrayList<>(am);
        for (int i = 0; i < am; i++) {
            UUID id = serializer.readUUID();
            String name = serializer.readString();
            list.add(new PartyMember(id, name));
        }
        return list;
    }
}
