package net.hypixel.servermanager;

import lombok.RequiredArgsConstructor;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyServerManager;
import net.hypixel.network.base.control.MasterController;

@RequiredArgsConstructor
public class ServerManager {
    private int identifier = -1;
    private final Config config;

    private MasterConnectionManager connectionManager;

    private MasterController controller;

    public void init() {
        this.connectionManager = new MasterConnectionManager();
        try {
            this.connectionManager.init("TODO", 1234);
            this.connectionManager.connect();

            this.connectionManager.request(new RequestIdentifyServerManager(config.serverType, config.serverCount, ServerState.ONLINE).setCallback(req -> {

            }));
            controller = new MasterController(this.connectionManager.client);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
