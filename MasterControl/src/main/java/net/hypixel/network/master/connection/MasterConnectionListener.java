package net.hypixel.network.master.connection;

import net.hypixel.network.packet.Packet;
import net.hypixel.network.packet.basic.request.PacketPalette;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.util.SecuredTCPConnection;
import net.hypixel.network.util.SecuredTCPServer;
import net.ultragrav.serializer.GravSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MasterConnectionListener extends SecuredTCPServer {
    public Logger logger = LoggerFactory.getLogger("ConnectionListener");

    enum ConnectionState {
        AUTH, FINISHED
    }

    private static class PendingConnection {
        public SecuredTCPConnection connection;
        public long lastMsg = System.currentTimeMillis();
    }

    private final Map<PendingConnection, ConnectionState> pending_connections = new ConcurrentHashMap<>();

    public boolean acceptingConnections = true;

    public MasterConnectionListener(int port) {
        super(port);
    }

    @Override
    public void handleConnection(SecuredTCPConnection connection) {
        if (!acceptingConnections) return;

        logger.debug("New pending connection from " + connection.getSocket().getRemoteSocketAddress().toString());

        PendingConnection pending = new PendingConnection();
        pending.connection = connection;

        pending_connections.put(pending, ConnectionState.AUTH);
    }

    public void tick() {
        for (Iterator<Map.Entry<PendingConnection, ConnectionState>> iterator = pending_connections.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<PendingConnection, ConnectionState> entry = iterator.next();
            try {
                if (System.currentTimeMillis() - entry.getKey().lastMsg > 1000) {
                    throw new RuntimeException("Pending connection timed out.");
                }

                GravSerializer serializer = entry.getKey().connection.next(false);
                if (serializer == null)
                    continue;

                entry.getKey().lastMsg = System.currentTimeMillis();

                if (entry.getValue() == ConnectionState.AUTH) {
                    String key = serializer.readString();

                    //Check key
                    if (MasterControl.getInstance().keyManager.use(key)) {
                        serializer = new GravSerializer();
                        serializer.writeString("OK");
                        logger.debug("Auth OK.");
                        entry.getKey().connection.send(serializer);
                        entry.setValue(ConnectionState.FINISHED);

                        //Pass to MasterControl
                        ServerConnection connection = new ServerConnection(entry.getKey().connection);
                        connection.parent = connection;
                        connection.apiKey = key;

                        //Send palette
                        Map<String, Integer> palette = new HashMap<>();
                        Packet.REGISTRY.asMap().forEach((a, b) -> palette.put(a, Packet.REGISTRY.getIdByIdentifier(a)));
                        connection.sendPalette(new PacketPalette(palette));
                        connection.serializeByPacketName = false;

                        MasterControl.getInstance().handleConnection(connection);
                    } else {
                        serializer = new GravSerializer();
                        serializer.writeString("KEY_REJECTED");
                        logger.debug("Key rejected: " + key + " for " +
                                entry.getKey().connection.getSocket().getRemoteSocketAddress());
                        entry.getKey().connection.send(serializer);
                        entry.getKey().connection.close();
                    }
                    iterator.remove();
                }

            } catch (Exception e) {
                logger.error("Failed to connect with " + entry.getKey().connection.getSocket().getRemoteSocketAddress(), e);
                try {
                    entry.getKey().connection.close(); //Close
                } catch (Exception exception) {
                    logger.error("Could not close connection", exception);
                }
                try {
                    iterator.remove(); //Remove
                } catch (IllegalStateException exception) {
                    logger.error("Unexpected error while removing connection", exception);
                }
            }
        }
    }
}
