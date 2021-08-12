package net.hypixel.config;

import net.hypixel.config.server.ProxyConfig;
import net.hypixel.network.base.ServerType;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.Meta;

import java.io.File;

public class ServerManagerConfig extends BaseConfig {
    /**
     * ServerManager IP to be used for subservers, if null it will be obtained from MasterControl
     */
    public String ip;

    public ServerType serverType;
    public int serverCount;

    public ServerManagerConfig(
            String masterControlIp, int masterControlPort, String masterControlKey,
            String ip, ServerType serverType, int serverCount) {
        super(masterControlIp, masterControlPort, masterControlKey);

        this.ip = ip;
        this.serverType = serverType;
        this.serverCount = serverCount;
    }

    public ServerManagerConfig(JsonMeta meta) {
        super(meta);

        this.ip = meta.get("ip");
        this.serverType = ServerType.valueOf(meta.get("serverType"));
        this.serverCount = meta.get("serverCount");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        if (ip != null) meta.set("ip", ip);
        meta.set("serverType", this.serverType.name());
        meta.set("serverCount", this.serverCount);

        return meta;
    }

    public static ServerManagerConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, ServerManagerConfig.class);
    }
}
