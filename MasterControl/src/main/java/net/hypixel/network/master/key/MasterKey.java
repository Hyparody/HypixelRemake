package net.hypixel.network.master.key;

import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;

import java.util.concurrent.atomic.AtomicInteger;

public class MasterKey implements MetaSerializable {
    public final String name;
    public final String key;
    public final AtomicInteger uses = new AtomicInteger(-1);

    public MasterKey(String name, String key, int uses) {
        this.name = name;
        this.key = key;
        this.uses.set(uses);
    }

    public MasterKey(String name, String key) {
        this.name = name;
        this.key = key;
    }

    public MasterKey(Meta meta) {
        this.name = meta.get("name");
        this.key = meta.get("key");
        this.uses.set(meta.get("uses"));
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", name);
        meta.set("key", key);
        meta.set("uses", uses.get());
        return meta;
    }
}
