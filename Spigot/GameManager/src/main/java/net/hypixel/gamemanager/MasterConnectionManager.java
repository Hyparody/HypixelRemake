package net.hypixel.gamemanager;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.util.events.EventSubscriptions;

public class MasterConnectionManager {

    public HyConnClient client = null;
    private String remote;
    private int port;

    public void init(String remote, int port, String apiKey) throws Exception {
        client = new HyConnClient(apiKey) {
            @Override
            public void onRequest(ConnRequest request) {
                EventSubscriptions.instance.publish(request);
            }
        };
        this.remote = remote;
        this.port = port;
    }

    public void connect() throws Exception {
        this.client.connect(remote, port);
    }
}
