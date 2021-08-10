package net.hypixel.servermanager;

import net.hypixel.network.base.connection.ConnRequest;

public class MasterConnectionManager {
    public ServerManagerConnClient client = null;
    private String remote;
    private int port;

    public void init(String remote, int port) {
        client = new ServerManagerConnClient("apiKey");
        this.remote = remote;
        this.port = port;
    }

    public void connect() throws Exception {
        this.client.connect(remote, port);
    }

    public void request(ConnRequest request) {
        client.request(request);
    }
}
