package net.hypixel.network.base.connection;

import net.hypixel.network.util.SecuredTCPClient;
import net.ultragrav.serializer.GravSerializer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class HyConnClient extends HyConnection {

    private String apiKey;

    private Map<Long, Consumer<ConnResponse>> callbackMap = new HashMap<>();

    /**
     * @param apiKey The api key
     */
    public HyConnClient(String apiKey) throws Exception {
        this.apiKey = apiKey;
    }

    public void connect(String remote, int remotePort) throws Exception {

        SecuredTCPClient client = new SecuredTCPClient();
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
}
