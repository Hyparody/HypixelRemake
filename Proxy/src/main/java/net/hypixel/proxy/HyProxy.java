package net.hypixel.proxy;

import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.packet.basic.RequestIdentifyProxy;
import net.hypixel.network.base.control.MasterController;
import net.hypixel.proxy.events.JoinEvent;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;

public class HyProxy extends Plugin {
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

        ProxyServer.getInstance().getPluginManager().registerListener(this, new JoinEvent());

        try {
            this.connectionManager.init("TODO", 1234);
            this.connectionManager.connect();

            this.connectionManager.request(new RequestIdentifyProxy(new ServerInfo("test_proxy", "localhost", 2000), ServerState.ONLINE)); // TODO: Change name to proxy's id
            controller = new MasterController(this.connectionManager.client);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
