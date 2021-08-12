package net.hypixel.proxy;

import net.hypixel.network.ServerMasterConnectionManager;
import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyProxy;

public class MasterConnectionManager extends ServerMasterConnectionManager<ProxyConnClient> {
    public MasterConnectionManager() {
        super(ProxyConnClient::new);
    }

    @Override
    public ConnRequest createIdentify() {
        return new RequestIdentifyProxy(new ServerInfo(name, server_ip, server_port), ServerState.ONLINE);
    }
}
