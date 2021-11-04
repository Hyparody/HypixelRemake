package net.hypixel.network.base.connection;

import net.hypixel.network.base.connection.packet.Packet;
import net.hypixel.network.base.connection.packet.basic.request.PacketPalette;
import net.hypixel.network.util.SecuredTCPConnection;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class HyConnection {
    private final Logger logger = LoggerFactory.getLogger("HyConnection");

    private static class Callback {
        public Consumer<ConnResponse> callback;
        public Runnable timeout;
        public long time = System.currentTimeMillis();

        public Callback(Consumer<ConnResponse> callback, Runnable timeout) {
            this.callback = callback;
            this.timeout = timeout;
        }
    }

    private static class FragmentCollector {
        private final GravSerializer collector = new GravSerializer();
        public int fragmentNum;
        private long lastCollection = System.currentTimeMillis();

        public long getLastCollection() {
            return lastCollection;
        }

        public void collect(byte[] arr) {
            lastCollection = System.currentTimeMillis();
            collector.append(arr);
            fragmentNum++;
        }

        public GravSerializer finish() {
            return collector;
        }
    }

    public SecuredTCPConnection connection;

    private final Map<Long, FragmentCollector> fragments = new ConcurrentHashMap<>();
    private final Map<Long, Callback> callbackMap = new ConcurrentHashMap<>();

    //Cleaning, getting rid of unused callbacks.
    public boolean doCleaning = true;

    public int fragmentSize = 50000;

    public SecuredTCPConnection getConnection() {
        return connection;
    }

    public volatile boolean serializeByPacketName = true;

    //A Method for setting the disconnect callback on the connection. It's a public field in connection.
    public void setDisconnectCallback(Runnable callback) {
        connection.setDisconnectCallback(callback);
    }

    /**
     * Polls the connection for packets.
     */
    public void poll() {
        if (doCleaning) {
            long time = System.currentTimeMillis();

            Iterator<Map.Entry<Long, Callback>> it = callbackMap.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Long, Callback> entry = it.next();
                if (time - entry.getValue().time > 10000) {
                    if (entry.getValue().timeout != null)
                        entry.getValue().timeout.run();
                    it.remove();
                }
            }

            fragments.entrySet().removeIf((entry -> time - entry.getValue().getLastCollection() > 10000));
        }

        GravSerializer s;
        while ((s = getConnection().next(false)) != null) {
            try {
                Meta meta = new Meta(s);
                String type = meta.get("type");
                long id = meta.get("id");
                byte[] data = meta.get("data");
                switch (type) {
                    case "response" -> handleResponse(id, new GravSerializer(data));
                    case "request" -> handleRequest(id, new GravSerializer(data));
                    case "palette" -> handlePalette(id, new GravSerializer(data));
                    case "fragment" -> {
                        boolean end = meta.getOrSet("end", false);

                        Callback callback = callbackMap.get(id);
                        if (callback != null) {
                            callback.time = System.currentTimeMillis(); //So it doesn't get cleaned up.
                        }

                        //Get fragment collector.
                        FragmentCollector collector = fragments.computeIfAbsent(id, (k) -> new FragmentCollector());
                        collector.collect(meta.get("data"));

                        if (end) {
                            //Finish collecting.
                            GravSerializer serializer = collector.finish();
                            fragments.remove(id);

                            //Create packet
                            String actualType = meta.get("fragment_type");

                            if (actualType.equals("response")) {
                                handleResponse(id, serializer);
                            } else if (actualType.equals("request")) {
                                handleRequest(id, serializer);
                            } else if (actualType.equals("palette")) {
                                handlePalette(id, serializer);
                            } else {
                                logger.error("Unknown fragment type: " + actualType);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                logger.error("Couldn't handle packet.");
                logger.error("packet size: " + s.toByteArray().length);
                e.printStackTrace();
            }
        }
    }

    /**
     * Handle a response.
     */
    private void handleResponse(long id, GravSerializer data) {
        /* Avoid handling response when none was requested */
        if (!callbackMap.containsKey(id))
            return;

        Consumer<ConnResponse> callback = callbackMap.remove(id).callback;
//                        System.out.println("Received response: " + id);
        if (callback == null)
            return;

        //Deserialize
        ConnResponse response = Packet.deserialize(data);
        response.reqId = id;

        try {
            callback.accept(response);
        } catch (Exception e) {
            logger.error("Error in packet callback", e);
        }
    }

    /**
     * Handle a request.
     */
    private void handleRequest(long id, GravSerializer data) {
        ConnRequest request = Packet.deserialize(data);
        request.reqId = id;
        onRequest(request);
    }

    /**
     * Handle a palette.
     */
    private void handlePalette(long id, GravSerializer data) {
        PacketPalette palette = Packet.deserialize(data);
        onPalette(palette);
    }

    /**
     * Called when a palette is received.
     *
     * @param palette The palette.
     */
    public void onPalette(PacketPalette palette) {
        Packet.REGISTRY.assumeIds(palette.ids);
        serializeByPacketName = false;
    }

    /**
     * Called when a request is received.
     *
     * @param request The request.
     */
    public void onRequest(ConnRequest request) {
    }

    /**
     * Sends a request and calls the callback when a response is received.
     *
     * @param request  The request.
     * @param callback The callback.
     */
    public void request(ConnRequest request, Consumer<ConnResponse> callback) {
        request.callback = callback;
        request(request);
    }

    /**
     * Sends a request and calls the callback when a response is received.
     *
     * @param request  The request.
     * @param callback The callback.
     * @param timeout  The timeout.
     */
    public void request(ConnRequest request, Consumer<ConnResponse> callback, Runnable timeout) {
        request.callback = callback;
        request.timeout = timeout;
        request(request);
    }

    /**
     * Sends a request to the server.
     *
     * @param request The request to send.
     */
    public void request(ConnRequest request) {
        if (connection.isClosed())
            return;
        Consumer<ConnResponse> callback = request.callback;
        if (callback != null)
            this.callbackMap.put(request.reqId, new Callback(callback, request.timeout));
        sendRequest(request);
    }

    /**
     * Sends a response to a request.
     *
     * @param reqId    The request id of the request to respond to.
     * @param response The response to send.
     */
    public void respond(long reqId, ConnResponse response) {
        response.reqId = reqId;
        sendResponse(response);
    }

    /**
     * Sends a palette to the server.
     *
     * @param palette The palette to send.
     */
    public void sendPalette(PacketPalette palette) {
        send0("palette", 0, palette); //Id should be ignored
    }

    private void sendRequest(ConnRequest request) {
        send0("request", request.reqId, request);
    }

    private void sendResponse(ConnResponse response) {
        send0("response", response.reqId, response);
    }

    /**
     * Sends a packet to the server.
     *
     * @param type   The type of the packet.
     * @param id     The id of the packet.
     * @param packet The packet to send.
     */
    private void send0(String type, long id, Packet packet) {
        if (connection.isClosed())
            return;

        GravSerializer serializer = new GravSerializer();
        Packet.serialize(serializer, packet, serializeByPacketName);
        byte[] data = serializer.toByteArray();

        if (data.length <= fragmentSize) {
            Meta meta = new Meta();
            meta.set("id", id);
            meta.set("type", type);
            meta.set("data", data);
            GravSerializer s = new GravSerializer();
            meta.serialize(s);
            getConnection().send(s);
        } else {
            //Send in fragments.
            int length = data.length;
            int numFragments = length / fragmentSize;
            int lastFragmentSize = length % fragmentSize;

            //Send fragments
            for (int i = 0; i < numFragments; i++) {
                byte[] fragment = new byte[fragmentSize];
                System.arraycopy(data, i * fragmentSize, fragment, 0, fragmentSize);
                sendFragment(id, type, fragment, i == numFragments - 1 && lastFragmentSize == 0);
            }

            //Send last fragment
            if (lastFragmentSize > 0) {
                byte[] fragment = new byte[lastFragmentSize];
                System.arraycopy(data, numFragments * fragmentSize, fragment, 0, lastFragmentSize);
                sendFragment(id, type, fragment, true);
            }
        }
    }

    /**
     * Send a fragment of a message.
     *
     * @param id   The id of the message to which this fragment belongs.
     * @param type The type of the fragment.
     * @param data The data of the fragment.
     * @param end  True if this is the last fragment of the message.
     */
    private void sendFragment(long id, String type, byte[] data, boolean end) {
        Meta meta = new Meta();
        meta.set("id", id);
        meta.set("type", "fragment");
        meta.set("fragment_type", type);
        meta.set("data", data);
        if (end) meta.set("end", true);

        GravSerializer s = new GravSerializer();
        meta.serialize(s);
        getConnection().send(s);
    }

}
