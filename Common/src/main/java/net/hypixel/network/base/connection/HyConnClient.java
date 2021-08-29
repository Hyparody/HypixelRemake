package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.basic.request.RequestKeepAlive;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.hypixel.network.util.SecuredTCPClient;
import net.ultragrav.serializer.GravSerializer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class HyConnClient extends HyConnection {
    private String apiKey;

    /**
     * @param apiKey The api key
     */
    public HyConnClient(String apiKey) {
        this.apiKey = apiKey;
    }

    public void connect(String remote, int remotePort) throws Exception {
        connect(remote, remotePort, 65536);
    }

    public void connect(String remote, int remotePort, int bufferSize) throws Exception {
        SecuredTCPClient client = new SecuredTCPClient(bufferSize);
        client.connect(remote, remotePort);

        this.connection = client.getConnection();

        GravSerializer serializer = new GravSerializer();
        serializer.writeString(apiKey);
        getConnection().send(serializer);
        serializer = getConnection().next(true);
        String response = serializer.readString();
        if (!response.equals("OK")) {
            throw new IllegalArgumentException("API Key not accepted!");
        }
    }

    @Override
    public void onRequest(ConnRequest request) {
        if (request instanceof RequestKeepAlive) {
            request(request);
        }
        RequestSubscriptions.getInstance().publish(request);
    }
}
