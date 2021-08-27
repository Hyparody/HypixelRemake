package net.hypixel.dev;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.map.HypixelMap;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class MapFile {
    public static void main(String[] args) throws IOException {
        File file = new File("map.map");
        byte[] bs = new GravSerializer(new FileInputStream(file)).toByteArray();

        JsonMeta meta = new JsonMeta();
        meta.set("mode", null);
        meta.set("name", "mainlobby");
        meta.set("data", bs);
        meta.set("data_compressed", false);

        GravSerializer ser = new GravSerializer();
        meta.serialize(ser);
        ser.writeToStream(new FileOutputStream("mainlobby"));
    }
}
