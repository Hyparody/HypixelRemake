package net.hypixel.proxy;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.packet.proxy.response.ResponseGetPlayerServer;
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
    }
}
