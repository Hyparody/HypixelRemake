package net.hypixel.network.base;

import net.hypixel.network.util.SecuredTCPClient;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class HyConnClient extends SecuredTCPClient {

    private String apiKey;

    private Map<Long, Consumer<ConnResponse>> callbackMap = new HashMap<>();

    public HyConnClient(String apiKey) throws Exception {
        this.apiKey = apiKey;
    }

    @Override
    public void connect(String remote, int remotePort) throws Exception {
        super.connect(remote, remotePort);
        GravSerializer serializer = new GravSerializer();
        serializer.writeString("auth");
        serializer.writeString(apiKey);
        getConnection().send(serializer);
        serializer = getConnection().next(true);
        String response = serializer.readString();
        if(!response.equals("OK")) {
            throw new IllegalArgumentException("API Key not accepted!");
        }
    }

    public void update() {
        GravSerializer s;
        while ((s = getConnection().next(false)) != null) {
            Meta meta = new Meta();
            String type = meta.get("type");
            if(type.equals("response")) {
                long id = meta.get("id");
                Consumer<ConnResponse> callback = callbackMap.get(id);
                if(callback == null)
                    continue;
                ConnResponse response = new ConnResponse(id, meta.get("data"));
                callback.accept(response);
            } else if(type.equals("request")) {
                //TODO
            }
        }
    }
}
