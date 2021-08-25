package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;
import net.hypixel.network.base.connection.packet.basic.request.PacketPalette;
import net.hypixel.network.util.SecuredTCPConnection;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

import javax.security.auth.callback.Callback;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class HyConnection {

    public SecuredTCPConnection connection;
    private Map<Long, Callback> callbackMap = new ConcurrentHashMap<>();
    public boolean doCleaning = true;

    public SecuredTCPConnection getConnection() {
        return connection;
    }

    public volatile boolean serializeByPacketName = true;

    public void poll() {
        if (doCleaning) {
            long time = System.currentTimeMillis();
            callbackMap.entrySet().removeIf(entry -> time - entry.getValue().time > 10000);
        }

        GravSerializer s;
        while ((s = getConnection().next(false)) != null) {
            try {
                Meta meta = new Meta(s);
                String type = meta.get("type");
                long id = meta.get("id");
                switch (type) {
                    case "response" -> {
                        Consumer<ConnResponse> callback = callbackMap.remove(id).callback;
//                        System.out.println("Received response: " + id);
                        if (callback == null)
                            continue;

                        //Deserialize
                        ConnResponse response = Packet.deserialize(new GravSerializer(meta.<byte[]>get("data")));
                        response.reqId = id;

                        try {
                            callback.accept(response);
                        } catch (Exception e) {
                            new RuntimeException("Error in packet callback.", e).printStackTrace();
                        }
                    }
                    case "request" -> {
                        ConnRequest request = Packet.deserialize(new GravSerializer(meta.<byte[]>get("data")));
                        request.reqId = id;
                        onRequest(request);
                    }
                    case "palette" -> {
                        PacketPalette palette = Packet.deserialize(new GravSerializer(meta.<byte[]>get("data")));
                        onPalette(palette);
                    }
                }
            } catch (Exception e) {
                System.out.println("Couldn't handle packet.");
                e.printStackTrace();
            }
        }
    }

    public void onPalette(PacketPalette palette) {
        Packet.REGISTRY.assumeIds(palette.ids);
        serializeByPacketName = false;
    }

    public void onRequest(ConnRequest request) {
    }



    public void request(ConnRequest request, Consumer<ConnResponse> callback) {
        request.callback = callback;
        request(request);
    }

    public void request(ConnRequest request) {
        Consumer<ConnResponse> callback = request.callback;
        if (callback != null)
            this.callbackMap.put(request.reqId, new Callback(callback));
        sendRequest(request);
    }

    public void respond(long reqId, ConnResponse response) {
        response.reqId = reqId;
        sendResponse(response);
    }

    public void sendPalette(PacketPalette palette) {
        send0("palette", 0, palette); //Id should be ignored
    }

    private void sendRequest(ConnRequest request) {
        send0("request", request.reqId, request);
    }

    private void sendResponse(ConnResponse response) {
        send0("response", response.reqId, response);
    }

    private void send0(String type, long id, Packet packet) {
        Meta meta = new Meta();
        meta.set("type", type);
        meta.set("id", id);

        GravSerializer serializer = new GravSerializer();
        Packet.serialize(serializer, packet, serializeByPacketName);
        meta.set("data", serializer.toByteArray());

        GravSerializer s = new GravSerializer();
        meta.serialize(s);
        getConnection().send(s);
    }

    private static class Callback {
        public Consumer<ConnResponse> callback;
        public long time = System.currentTimeMillis();

        public Callback(Consumer<ConnResponse> callback) {
            this.callback = callback;
        }
    }
}
