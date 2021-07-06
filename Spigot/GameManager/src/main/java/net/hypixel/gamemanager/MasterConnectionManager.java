package net.hypixel.gamemanager;

import net.hypixel.network.base.connection.HyConnClient;

public class MasterConnectionManager {

    public HyConnClient client = null;
    private String remote;
    private int port;

    public void init(String remote, int port) throws Exception {
        client = new HyConnClient("apiKey");
    }

    public void connect() throws Exception {
        this.client.connect(remote, port);
    }
}
