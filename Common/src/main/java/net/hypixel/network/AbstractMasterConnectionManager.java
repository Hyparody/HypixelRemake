package net.hypixel.network;

import net.hypixel.config.BaseConfig;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.control.MasterController;

import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Function;

public abstract class AbstractMasterConnectionManager<T extends HyConnClient> {
    private Function<String, T> clientCreator;

    public T client;
    private String remote;
    private int port;

    public MasterController controller;

    public AbstractMasterConnectionManager(Function<String, T> clientCreator) {
        this.clientCreator = clientCreator;
    }

    public void init(BaseConfig config) {
        init(config.masterControlIp, config.masterControlPort, config.masterControlKey);
    }

    private void init(String remote, int port, String apiKey) {
        client = clientCreator.apply(apiKey);
        this.remote = remote;
        this.port = port;

        this.controller = new MasterController(client);
    }

    public void connect() throws Exception {
        this.client.connect(remote, port);
        onConnect();
    }
    public void connect(int bufferSize) throws Exception {
        this.client.connect(remote, port, bufferSize);
        onConnect();;
    }

    public void autoPoll() {
        Timer timer = new Timer("Master Connection");
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                client.poll();
            }
        }, 50, 50);
    }

    public void request(ConnRequest request) {
        client.request(request);
    }

    /**
     * Called when a successful connection was initiated
     * Can be used to send a identify request
     */
    public abstract void onConnect();

    public boolean isOpen() {
        return client.connection != null && !client.connection.isClosed();
    }
}
