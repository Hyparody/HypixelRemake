package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;
import net.hypixel.network.base.connection.packet.basic.PacketPalette;
import net.hypixel.network.util.SecuredTCPConnection;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class HyConnection {

    public SecuredTCPConnection connection;
    private Map<Long, Consumer<ConnResponse>> callbackMap = new ConcurrentHashMap<>();

    public SecuredTCPConnection getConnection() {
        return connection;
    }

    public void poll() {
        GravSerializer s;
        while ((s = getConnection().next(false)) != null) {
            try {
                Meta meta = new Meta(s);
                String type = meta.get("type");
                long id = meta.get("id");
                if (type.equals("response")) {
                    Consumer<ConnResponse> callback = callbackMap.remove(id);
                    if (callback == null)
                        continue;

                    //Deserialize
                    ConnResponse response = Packet.deserialize(meta.get("data"));
                    response.reqId = id;

                    callback.accept(response); //TODO Pass onto thread pool maybe?
                } else if (type.equals("request")) {
                    ConnRequest request = Packet.deserialize(meta.get("data"));
                    onRequest(request);
                } else if(type.equals("palette")) {
                    PacketPalette palette = Packet.deserialize(meta.get("data"));
                    palette
                }
            } catch (Exception e) {
                System.out.println("Couldn't handle packet.");
                e.printStackTrace();
            }
        }
    }

    public void onPalette(PacketPalette palette) {

    }

    public void onRequest(ConnRequest request) {};

    public void request(ConnRequest request) {
        Consumer<ConnResponse> callback = request.callback;
        if (callback != null)
            this.callbackMap.put(request.reqId, callback);
        sendRequest(request); //TODO request id
    }

    public void respond(long reqId, ConnResponse response) {
        response.reqId = reqId;
        sendResponse(response);
    }

    private void sendRequest(ConnRequest request) {
        Meta meta = new Meta();
        meta.set("type", "request");
        meta.set("id", request.reqId);

        GravSerializer serializer = new GravSerializer();
        Packet.serialize(serializer, request);
        meta.set("data", serializer);

        GravSerializer s = new GravSerializer();
        meta.serialize(s);
        getConnection().send(s);
    }

    private void sendResponse(ConnResponse response) {
        Meta meta = new Meta();
        meta.set("type", "response");
        meta.set("id", response.reqId);

        GravSerializer serializer = new GravSerializer();
        Packet.serialize(serializer, response);
        meta.set("data", serializer);

        GravSerializer s = new GravSerializer();
        meta.serialize(s);
        getConnection().send(s);
    }
}
