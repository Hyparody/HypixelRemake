package net.hypixel.proxy;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseGetPlayerServer;
import net.hypixel.network.base.connection.packet.basic.request.RequestKeepAlive;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.UUID;

public class ProxyConnClient extends HyConnClient {
    /**
     * @param apiKey The api key
     */
    public ProxyConnClient(String apiKey) {
        super(apiKey);
    }

    @Override
    public void onRequest(ConnRequest request) {
        super.onRequest(request);
        if (request instanceof RequestGetPlayerServer) {
            UUID id = ((RequestGetPlayerServer) request).player;
            ProxiedPlayer pl = ProxyServer.getInstance().getPlayer(id);
            String server = pl.getServer().getInfo().getName();
            respond(request.reqId, new ResponseGetPlayerServer(server));
        }
    }
}
