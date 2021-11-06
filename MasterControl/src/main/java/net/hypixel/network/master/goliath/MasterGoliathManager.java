package net.hypixel.network.master.goliath;

import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyProxy;
import net.hypixel.network.base.connection.packet.goliath.request.RequestIdentifyGoliath;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerIdentifyEvent;
import net.hypixel.network.master.proxymanager.MasterProxyManager;
import net.hypixel.network.master.proxymanager.Proxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class MasterGoliathManager {
    private Logger logger = LoggerFactory.getLogger("MasterProxyManager");

    private List<Goliath> goliaths = new ArrayList<>();

    public MasterGoliathManager() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterGoliathManager.class);
    }

    @MasterRequestSubscription
    private void onIdentify(ServerConnection connection, RequestIdentifyGoliath request) {
        Goliath goliath = new Goliath(connection);
        connection.parent = goliath;
        logger.info("Received Goliath identification");

        goliaths.add(goliath);
    }
}
