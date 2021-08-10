package net.hypixel.proxy;

import lombok.Getter;
import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.packet.basic.RequestIdentifyProxy;
import net.hypixel.network.base.control.MasterController;
import net.hypixel.proxy.events.JoinEvent;
import net.hypixel.proxy.server.ServerManager;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;

@Getter
public class HyProxy extends Plugin {
    private ProxyPlayerManager playerManager;
    private ServerManager serverManager;

    private MasterConnectionManager connectionManager;

    public MasterController controller;

    private static HyProxy instance;
    public static HyProxy getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        this.connectionManager = new MasterConnectionManager();

        ProxyServer.getInstance().getPluginManager().registerListener(this, new JoinEvent(this));

        try {
            this.connectionManager.init("TODO", 1234);
            this.connectionManager.connect();

            this.connectionManager.request(new RequestIdentifyProxy(new ServerInfo("test_proxy", "localhost", 2000), ServerState.ONLINE)); // TODO: Change name to proxy's id
            controller = new MasterController(this.connectionManager.client);

            this.playerManager = new ProxyPlayerManager(this.connectionManager.client);
            this.serverManager = new ServerManager(this);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
