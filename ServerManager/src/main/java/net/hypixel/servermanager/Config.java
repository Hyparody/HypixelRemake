package net.hypixel.servermanager;

import net.hypixel.network.base.server.ServerType;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.util.JsonUtil;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Config {
    public final ServerType serverType;
    public final int serverCount;

    public final String masterControlIp;
    public final int masterControlPort;

    public Config(File file) {
        String config;
        try (FileInputStream is = new FileInputStream(file)) {
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            byte[] buf = new byte[2048];
            int i;
            while ((i = is.read(buf)) != -1) {
                os.write(buf, 0, i);
            }
            os.close();
            config = os.toString();
        } catch(IOException e) {
            throw new RuntimeException(e);
        }

        JsonMeta meta = JsonUtil.readJson(config);
        this.serverType = ServerType.valueOf(meta.get("serverType"));
        this.serverCount = meta.get("serverCount");

        this.masterControlIp = meta.get("mastercontrol.ip");
        this.masterControlPort = meta.get("mastercontrol.port");
    }
}
