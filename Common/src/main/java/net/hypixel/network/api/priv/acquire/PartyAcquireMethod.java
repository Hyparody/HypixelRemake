package net.hypixel.network.api.priv.acquire;

import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

import java.util.UUID;

public class PartyAcquireMethod implements MetaSerializable {
    public UUID partyId;
    public UUID playerId;
    public String playerName;

    public PartyAcquireMethod(String playerName) {
        this.playerName = playerName;
    }

    public PartyAcquireMethod(UUID id, boolean isPlayer) {
        if(isPlayer) {
            this.playerId = id;
        } else {
            this.partyId = id;
        }
    }

    public int getMethod() {
        if(partyId != null) return 0;
        if(playerId != null) return 1;
        return 2;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("method", getMethod());
        meta.set("data", partyId != null ? partyId : (playerId != null ? playerId : playerName));
        return meta;
    }

    public static PartyAcquireMethod deserialize(Meta meta) {
        int type = meta.get("method");
        if(type == 0) {
            return new PartyAcquireMethod(meta.get("data"),false);
        } else if (type == 1) {
            return new PartyAcquireMethod(meta.get("data"),true);
        } else if(type == 2) {
            return new PartyAcquireMethod(meta.get("data"));
        }
        return null;
    }
}
