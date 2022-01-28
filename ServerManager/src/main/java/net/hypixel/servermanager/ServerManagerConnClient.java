package net.hypixel.servermanager;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.packet.basic.request.RequestFullShutdown;
import net.hypixel.network.packet.basic.request.RequestServerShutdown;
import net.hypixel.network.packet.servermanager.request.RequestCreateServer;
import net.hypixel.network.packet.servermanager.request.RequestGetCapacity;
import net.hypixel.network.packet.servermanager.request.RequestServerManagerListServers;
import net.hypixel.network.packet.servermanager.response.ResponseCreateServer;
import net.hypixel.network.packet.servermanager.response.ResponseGetCapacity;
import net.hypixel.network.packet.servermanager.response.ResponseServerManagerListServers;
import net.hypixel.network.base.server.BasicServerReport;

import java.util.ArrayList;
import java.util.List;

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
        super.onRequest(request);
        if (request instanceof RequestGetCapacity) {
            respond(request.reqId, new ResponseGetCapacity(parent.getServerCount(), parent.config.serverCount));
        }
        if (request instanceof RequestCreateServer) {
            RequestCreateServer requestCreateServer = (RequestCreateServer) request;
            if (parent.config.serverType != null && requestCreateServer.settings.getServerType() != parent.config.serverType) {
                respond(request.reqId, new ResponseCreateServer(false, parent.getServerCount(), null)); // TODO: Error handling in response
                return;
            }

            ManagedServer server = parent.createServer(requestCreateServer.settings);
            if (server == null) { // Usually called when ServerManager is at capacity, can be the result of errors during server creation
                respond(request.reqId, new ResponseCreateServer(false, parent.getServerCount(), null));
                return;
            }

            respond(request.reqId, new ResponseCreateServer(true, parent.getServerCount(), server.createInfo()));
        }
        if (request instanceof RequestServerManagerListServers) {
            List<BasicServerReport> reportList = new ArrayList<>();
            for (ManagedServer managedServer : parent.getManagedServers()) {
                reportList.add(new BasicServerReport(managedServer.getType(),
                        managedServer.createInfo(),
                        managedServer.settings.getGameType(),
                        managedServer.settings.getGameMode(),
                        managedServer.settings.getMap()));
            }
            respond(request.reqId, new ResponseServerManagerListServers(reportList));
        }
        if (request instanceof RequestServerShutdown) {
            parent.shutdown();
        }
    }
}
