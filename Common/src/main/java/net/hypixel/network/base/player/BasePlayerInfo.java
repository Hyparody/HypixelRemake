package net.hypixel.network.base.player;

import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

import java.util.UUID;

public class BasePlayerInfo implements MetaSerializable {
    public UUID id;
    public String name;
    public JsonMeta data;

    public BasePlayerInfo(UUID id, String name, JsonMeta data) {
        this.id = id;
        this.name = name;
        this.data = data;
    }

    public static BasePlayerInfo deserialize(Meta meta) {
        return new BasePlayerInfo(meta.get("id"), meta.get("name"), meta.get("data"));
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("id", id);
        meta.set("name", name);
        meta.set("data", data);
        return meta;
    }
}
