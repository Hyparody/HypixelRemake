package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Superclass for ManagedParty and possibly CachedParty in the future
 */
public abstract class Party {
    public Map<UUID, Member> players = new HashMap<>();
    public final ReentrantLock lock = new ReentrantLock(true);

    public ReentrantLock getLock() {
        return lock;
    }

    public List<UUID> getPlayers() {
        lock.lock();
        try {
            return new ArrayList<>(players.keySet());
        } finally {
            lock.unlock();
        }
    }

    public Member getAsMember(UUID player) {
        lock.lock();
        Member member = players.get(player);
        lock.unlock();
        return member;
    }

    /**
     * Add a player to this party.
     */
    public void addPlayer(UUID player) {
        getLock().lock();
        players.putIfAbsent(player, new Member(player));
        if(players.size() == 1) {
            players.get(player).title = Title.LEADER;
        }
        getLock().unlock();
    }
    /**
     * Remove a player from this party.
     */
    public void removePlayer(UUID player) {
        lock.lock();
        players.remove(player);
        lock.unlock();
    }

    public abstract UUID getId();

    public abstract JsonMeta toJsonMeta();


    public static class Member implements JsonMetaSerializable {
        public volatile Title title = Title.MEMBER;
        public final UUID id;

        public Member(UUID id) {
            this.id = id;
        }

        public static Member deserialize(JsonMeta meta) {
            Member member = new Member(meta.get("id"));
            member.title = meta.get("title");
            return member;
        }

        @Override
        public JsonMeta serialize() {
            JsonMeta meta = new JsonMeta();
            meta.set("id", id);
            meta.set("title", title);
            return meta;
        }
    }

    public enum Title {
        MEMBER, MODERATOR, LEADER
    }
}
