package net.hypixel.bedwars;

import net.hypixel.util.BlockOverride;
import net.minecraft.server.v1_12_R1.Blocks;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class GameSettings {
    public GameSettings() {
        explosionResistances();
    }

    BlockOverride glass = new BlockOverride(Blocks.GLASS);

    private void explosionResistances() {
        glass.set("durability", Float.MAX_VALUE);
    }

    private void disableExplosionResistances() {
        glass.revertAll();
    }

    public void disable() {
        disableExplosionResistances();
    }

    public static void main(String[] args) throws IOException {
        File file = new File("mainlobby");

        //Fields are mode, name, data, data_compressed
        JsonMeta meta = new JsonMeta();
        meta.set("mode", null);
        meta.set("name", "mainlobby");
        meta.set("data", new GravSerializer(new FileInputStream(file)).toByteArray());
        meta.set("data_compressed", false);

        GravSerializer serializer = new GravSerializer();
        meta.serialize(serializer);
        serializer.writeToStream(new FileOutputStream(file));
        System.out.println("done.");
    }
}
