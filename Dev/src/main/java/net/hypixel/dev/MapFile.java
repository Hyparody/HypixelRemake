package net.hypixel.dev;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.map.HypixelMap;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.compressors.StandardCompressor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class MapFile {
    public static void main(String[] args) throws IOException {
        File file = new File("map.map");
        byte[] bs = new GravSerializer(new FileInputStream(file)).toByteArray();

        JsonMeta meta = new JsonMeta();
        meta.set("mode", "bedwars_four_four");
        meta.set("name", "ashore");
        meta.set("data", StandardCompressor.instance.compress(bs));
        meta.set("data_compressed", true);

        GravSerializer ser = new GravSerializer();
        meta.serialize(ser);
        ser.writeToStream(new FileOutputStream("ashore"));
    }
}
