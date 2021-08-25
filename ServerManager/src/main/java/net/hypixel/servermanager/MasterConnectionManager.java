package net.hypixel.servermanager;

import net.hypixel.config.ServerManagerConfig;
import net.hypixel.network.AbstractMasterConnectionManager;
import net.hypixel.network.base.server.ServerType;

import java.util.Timer;
import java.util.TimerTask;

public class MasterConnectionManager extends AbstractMasterConnectionManager<ServerManagerConnClient> {
    private ServerType serverType;
    private int serverCount;

    public MasterConnectionManager(ServerManager serverManager) {
        super(str -> new ServerManagerConnClient(serverManager, str));
    }

    public void init(ServerManagerConfig config) {
        super.init(config);

        this.serverType = config.serverType;
        this.serverCount = config.serverCount;
    }

    @Override
    public void onConnect() {
        client.doCleaning = false;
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
}
