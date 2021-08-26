package net.hypixel.network.master.connection;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnection;
import net.hypixel.network.base.connection.packet.basic.request.RequestDisconnect;
import net.hypixel.network.base.connection.packet.basic.request.RequestKeepAlive;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.event.ServerManagerDisconnectEvent;
import net.hypixel.network.master.servermanager.ServerManager;
import net.hypixel.network.util.SecuredTCPConnection;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServerConnection extends HyConnection {
    public volatile Object parent;
    public long lastKeepAlive = System.currentTimeMillis();
    public String apiKey;

    public final Map<String, Runnable> onDisconnect = new ConcurrentHashMap<>();

    public ServerConnection(SecuredTCPConnection connection) {
        this.connection = connection;
    }

    public void sendKeepAlive() {
        if (!connection.isClosed()) {
//            System.out.println("KeepAlive for " + parent);
            request(new RequestKeepAlive());
        } else {
            disconnect("Connection Closed");
        }
    }

    @Override
    public void onRequest(ConnRequest request) {
        if (request instanceof RequestKeepAlive) {
//            System.out.println("KeepAlive from " + parent);
            lastKeepAlive = System.currentTimeMillis();
            return;
        } else if (request instanceof RequestDisconnect) {
            disconnect0();
        }
        RequestSubscriptions.getInstance().publish(parent, request);
    }

    public void disconnect(String reason) {
        if (!connection.isClosed())
            request(new RequestDisconnect(reason));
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
            getConnection().close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
