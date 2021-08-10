package net.hypixel.servermanager;

import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.connection.packet.basic.RequestIdentifyProxy;
import net.hypixel.network.base.connection.packet.proxy.request.RequestGetPlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseGetPlayerServer;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestGetCapacity;
import net.hypixel.network.base.control.MasterController;

import java.util.UUID;

public class ServerManagerConnClient extends HyConnClient {
    /**
     * @param apiKey The api key
     */
    public ServerManagerConnClient(String apiKey) {
        super(apiKey);
    }

    @Override
    public void onRequest(ConnRequest request) {
        if (request instanceof RequestGetCapacity) {

        }
    }
}
