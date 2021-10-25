package net.hypixel.network.base.map;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameTypes;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;
import org.jetbrains.annotations.Nullable;

public class HypixelMap implements MetaSerializable {
    public final byte[] map; //Compressed
    public final String name;
    @Nullable
    public final GameMode mode;

    public HypixelMap(byte[] map, String name, @Nullable GameMode mode) {
        this.map = map;
        this.name = name;
        this.mode = mode;
    }

    public static HypixelMap deserialize(Meta meta) {
        return new HypixelMap(meta.get("map"), meta.get("name"), meta.get("mode"));
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", name);
        meta.set("mode", mode);
        meta.set("map", map);
        return meta;
    }
}
