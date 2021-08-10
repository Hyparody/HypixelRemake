package net.hypixel.servermanager;

import net.hypixel.network.base.ServerType;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.util.JsonUtil;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Start {
    public static void main(String[] args) {
        File cfg = new File("config.json");

        String config;
        try (FileInputStream is = new FileInputStream(cfg)) {
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            byte[] buf = new byte[2048];
            int i;
            while ((i = is.read(buf)) != -1) {
                os.write(buf, 0, i);
            }
            os.close();
            config = os.toString();
        } catch(IOException e) {
            e.printStackTrace();
            return;
        }

        JsonMeta meta = JsonUtil.readJson(config);

        ServerType serverType = ServerType.valueOf(meta.get("serverType"));
        int serverCount = meta.getOrSet("serverCount", defaultCount(serverType));

        new ServerManager(serverType, serverCount).init();
    }

    private static int defaultCount(ServerType type) {
        if (type == ServerType.MINI) return 15;
        if (type == ServerType.LOBBY) return 3;
        return 1;
    }
}
