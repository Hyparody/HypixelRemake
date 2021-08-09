package net.hypixel.proxy;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;

public class MasterConnectionManager {
    public ProxyConnClient client = null;
    private String remote;
    private int port;

    public void init(String remote, int port) {
        client = new ProxyConnClient("apiKey");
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
