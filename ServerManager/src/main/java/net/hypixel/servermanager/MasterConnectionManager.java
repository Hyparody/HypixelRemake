package net.hypixel.servermanager;

import net.hypixel.config.ServerManagerConfig;
import net.hypixel.network.base.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyServerManager;

import java.util.function.Function;

public class MasterConnectionManager extends net.hypixel.network.MasterConnectionManager<ServerManagerConnClient> {
    private ServerType serverType;
    private int serverCount;

    public MasterConnectionManager(ServerManager serverManager) {
        super(str -> new ServerManagerConnClient(serverManager, str));
    }

    public void init(ServerManagerConfig config) {
        super.init(config);

        this.serverType = config.serverType;
        this.serverCount = config.serverCount;
    }

    @Override
    public void onConnect() {
    }
}
