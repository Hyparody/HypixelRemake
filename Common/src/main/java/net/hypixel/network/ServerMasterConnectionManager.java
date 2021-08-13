package net.hypixel.network;

import net.hypixel.config.server.ServerConfig;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;

import java.util.function.Function;

public abstract class ServerMasterConnectionManager<T extends HyConnClient> extends AbstractMasterConnectionManager<T> {
    protected String name;
    protected String server_ip;
    protected int server_port;

    public ServerMasterConnectionManager(Function<String, T> clientCreator) {
        super(clientCreator);
    }

    public void init(ServerConfig config) {
        super.init(config);

        this.name = config.name;
        this.server_ip = config.ip;
        this.server_port = config.port;
    }

    @Override
    public void onConnect() {
        request(createIdentify());
    }

    public abstract ConnRequest createIdentify();
}
