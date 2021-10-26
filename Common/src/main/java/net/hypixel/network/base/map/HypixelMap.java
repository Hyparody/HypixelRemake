package net.hypixel.network.base.map;

import net.hypixel.network.base.game.GameMode;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.jetbrains.annotations.Nullable;

public class HypixelMap implements MetaSerializable {
    public final byte[] map; //Compressed
    public final String name;
//    public final String displayName;
    @Nullable
    public final GameMode mode;

    public HypixelMap(byte[] map, String name, @Nullable GameMode mode) {
        this.map = map;
        this.name = name;
        this.mode = mode;

        // TODO
//        GravSerializer mapReader = new GravSerializer(StandardCompressor.instance.decompress(this.map));
//        mapReader.readString();
//        Meta parsed = new Meta(mapReader);
//        this.displayName = parsed.get("name");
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
