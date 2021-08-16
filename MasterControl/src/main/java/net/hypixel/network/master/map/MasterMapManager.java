package net.hypixel.network.master.map;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.compressors.StandardCompressor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class MasterMapManager {

    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, MasterMap> byName = new HashMap<>();
    private final Map<GameMode, List<MasterMap>> modeByName = new HashMap<>();

    private final File folder;

    public MasterMapManager(File folder) {
        this.folder = folder;
    }

    private MasterMap load(File file) throws IOException {
        JsonMeta meta = JsonMeta.deserialize(new GravSerializer(new FileInputStream(file)));
        GameMode mode = meta.get("mode");
        String name = meta.get("name");
        byte[] data = meta.get("data");
        boolean compressed = meta.get("data_compressed");
        if (!compressed) {
            data = StandardCompressor.instance.compress(data);
        }
        return new MasterMap(data, name, mode);
    }

}
