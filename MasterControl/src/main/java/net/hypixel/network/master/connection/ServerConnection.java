package net.hypixel.network.master.connection;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnection;
import net.hypixel.network.packet.basic.request.RequestDisconnect;
import net.hypixel.network.packet.basic.request.RequestKeepAlive;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.event.ServerManagerDisconnectEvent;
import net.hypixel.network.master.servermanager.ServerManager;
import net.hypixel.network.util.SecuredTCPConnection;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServerConnection extends HyConnection {
    public volatile Object parent;
    public long lastKeepAlive = System.currentTimeMillis();
    public String apiKey;

    public final Map<String, Runnable> onDisconnect = new ConcurrentHashMap<>();

    public ServerConnection(SecuredTCPConnection connection) {
        this.connection = connection;
        setDisconnectCallback(this::disconnect0);
    }

    public void sendKeepAlive() {
        if (!connection.isClosed()) {
            request(new RequestKeepAlive());
        }
    }

    @Override
    public void onRequest(ConnRequest request) {
        if (request instanceof RequestKeepAlive) {
            lastKeepAlive = System.currentTimeMillis();
            return;
        } else if (request instanceof RequestDisconnect) {
            disconnect0();
        }
        MasterRequestSubscriptions.getInstance().publish(parent, request);
    }

    public synchronized void disconnect(String reason) {
        if (!connection.isClosed()) {
            request(new RequestDisconnect(reason));
            // Ensure the last packet is sent
            try {
                getConnection().getSocket().getOutputStream().flush();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }
        disconnect0();
    }

    private void disconnect0() {
        MasterControl.getInstance().onDisconnect(this);
        onDisconnect.values().forEach(Runnable::run);

        if (parent instanceof Server) {
            MasterEvents.getInstance().publish(new ServerDisconnectEvent((Server) parent));
        }
        if (parent instanceof ServerManager) {
            MasterEvents.getInstance().publish(new ServerManagerDisconnectEvent((ServerManager) parent));
        }

        try {
            if (!getConnection().isClosed()) {
                getConnection().close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
