package net.hypixel.servermanager;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestGetCapacity;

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
