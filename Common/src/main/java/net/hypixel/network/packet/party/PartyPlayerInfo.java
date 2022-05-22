package net.hypixel.network.packet.party;

import lombok.AllArgsConstructor;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

import java.util.UUID;

@AllArgsConstructor
public class PartyPlayerInfo implements JsonMetaSerializable {
    public UUID id;
    public String name;
    public String displayName;

    public static PartyPlayerInfo deserialize(JsonMeta meta) {
        return new PartyPlayerInfo(meta.get("id"), meta.get("name"), meta.get("displayName"));
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("id", id)
                .set("name", name)
                .set("displayName", displayName);
    }
}
