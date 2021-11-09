package net.hypixel.network.master.proxymanager;

import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyProxy;
import net.hypixel.network.base.connection.packet.proxy.request.RequestListProxies;
import net.hypixel.network.base.connection.packet.proxy.request.RequestMovePlayerPlayer;
import net.hypixel.network.base.connection.packet.proxy.request.RequestMovePlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseListProxies;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseMovePlayer;
import net.hypixel.network.base.server.BasicServerReport;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.*;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerDisconnectEvent;
import net.hypixel.network.master.event.ServerIdentifyEvent;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import net.hypixel.network.master.proxymanager.player.PlayerManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MasterProxyManager {
    private Logger logger = LoggerFactory.getLogger("MasterProxyManager");

    public final PlayerManager playerManager = new PlayerManager();

    private final Map<String, Proxy> proxies = new ConcurrentHashMap<>();

    public MasterProxyManager() {
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterProxyManager.class);
    }

    public Proxy getProxy(String name) {
        return this.proxies.get(name);
    }

    public void addProxy(Proxy proxy) {
        this.proxies.put(proxy.getName(), proxy);
    }

    public void removeProxy(String name) {
        proxies.remove(name);
    }

    public Collection<Proxy> getProxies() {
        return proxies.values();
    }

    //
    // Events
    //

    @MasterRequestSubscription
    private void onIdentify(ServerConnection connection, RequestIdentifyProxy request) {
        Proxy proxy = new Proxy(request.serverInfo, request.serverState, connection);
        connection.parent = proxy;
        logger.info("Received Proxy identification: " + request.serverInfo);
        addProxy(proxy);

        ServerIdentifyEvent event = new ServerIdentifyEvent(ServerType.PROXY, proxy);
        MasterEvents.getInstance().publish(event);
    }


    @MasterRequestSubscription
    private void onSend(Server sender, RequestMovePlayerServer request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);

        if (player == null)
            throw new IllegalStateException("player cannot be null. From: " + sender); //possibly change to just return

        // Forward the request to the correct proxy
        player.proxy.getConnection().request(request, (r) -> sender.getConnection().respond(r.reqId, r));
    }

    @MasterRequestSubscription
    private void onSend(Server sender, RequestMovePlayerPlayer request) {
        MasterPlayer player = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.player);
        MasterPlayer player2 = MasterControl.getInstance().proxyManager.playerManager.getPlayer(request.destinationPlayer);

        if (player == null || player2 == null)
            throw new IllegalStateException("Player or player2 cannot be null. From: " + sender); //possibly change to just return

        Server server = player2.getServer();
        if (server == null) {
            sender.getConnection().respond(request.reqId, new ResponseMovePlayer(false));
            return;
        }
        player.send(server, b -> sender.getConnection().respond(request.reqId, new ResponseMovePlayer(b)));
    }

    @MasterRequestSubscription
    private void onListProxies(RequestMaker sender, RequestListProxies request) {
        List<BasicServerReport> reportList = new ArrayList<>();
        for (Proxy proxy : proxies.values()) {
            reportList.add(new BasicServerReport(ServerType.PROXY, proxy.getServerInfo(), proxy.getPlayers().size()));
        }
        sender.respond(request.reqId, new ResponseListProxies(reportList));
    }

    @MasterEventHandler
    private void onDisconnect(ServerDisconnectEvent event) {
        if (event.server instanceof Proxy) {
            removeProxy(event.server.serverInfo.name);
        }
    }
}
