package net.hypixel.config;

import net.hypixel.network.base.server.ServerType;
import net.hypixel.util.FileUtil;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;

/**
 * Config for a ServerManager
 */
public class ServerManagerConfig extends BaseConfig {
    /**
     * ServerManager IP to be used for subservers, if null it will be obtained from MasterControl
     */
    public String ip;

    public ServerType serverType = null;
    public int serverCount;

    public String serverMemory;

    public ServerManagerConfig(
            String masterControlIp, int masterControlPort, String masterControlKey, // BaseConfig
            String ip, ServerType serverType, int serverCount, String serverMemory // ServerManagerCpnfig
    ) {
        super(masterControlIp, masterControlPort, masterControlKey);

        this.ip = ip;
        this.serverType = serverType;
        this.serverCount = serverCount;
        this.serverMemory = serverMemory;
    }

    public ServerManagerConfig(JsonMeta meta) {
        super(meta);

        this.ip = meta.get("ip");
        if (meta.has("serverType")) this.serverType = ServerType.valueOf(meta.get("serverType"));
        this.serverCount = meta.get("serverCount");
        this.serverMemory = meta.get("serverMemory");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = super.serialize();

        if (ip != null) meta.set("ip", ip);
        if (this.serverType != null) meta.set("serverType", this.serverType.name());
        meta.set("serverCount", this.serverCount);
        meta.set("serverMemory", this.serverMemory);

        return meta;
    }

    public static ServerManagerConfig fromFile(File f) {
        return FileUtil.readObjectJson(f, ServerManagerConfig.class);
    }
}
