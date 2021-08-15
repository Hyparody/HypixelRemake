package net.hypixel.servermanager;

import lombok.extern.slf4j.Slf4j;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestCreateServer;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestGetCapacity;
import net.hypixel.network.base.connection.packet.servermanager.response.ResponseCreateServer;
import net.hypixel.network.base.connection.packet.servermanager.response.ResponseGetCapacity;

public class ServerManagerConnClient extends HyConnClient {
    private ServerManager parent;

    /**
     * @param apiKey The api key
     */
    public ServerManagerConnClient(ServerManager parent, String apiKey) {
        super(apiKey);

        this.parent = parent;
    }

    @Override
    public void onRequest(ConnRequest request) {
        if (request instanceof RequestGetCapacity) {
            respond(request.reqId, new ResponseGetCapacity(parent.getServerCount(), parent.config.serverCount));
        }
        if (request instanceof RequestCreateServer) {
            RequestCreateServer requestCreateServer = (RequestCreateServer) request;
            if (requestCreateServer.settings.getServerType() != parent.config.serverType) {
                respond(request.reqId, new ResponseCreateServer(false, parent.getServerCount(), null)); // TODO: Error handling in response
                return;
            }

            ManagedServer server = parent.createServer(requestCreateServer.settings.getGameType(), requestCreateServer.settings.getGameMode());
            if (server == null) { // Usually called when ServerManager is at capacity, can be the result of errors during server creation
                respond(request.reqId, new ResponseCreateServer(false, parent.getServerCount(), null));
                return;
            }

            respond(request.reqId, new ResponseCreateServer(true, parent.getServerCount(), server.createInfo()));
        }
    }
}
