package net.hypixel.gamemanager;

import net.hypixel.network.ServerMasterConnectionManager;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.connection.packet.basic.request.RequestKeepAlive;
import net.hypixel.util.events.EventSubscriptions;

public class MasterConnectionManager extends ServerMasterConnectionManager<HyConnClient> {
    public MasterConnectionManager() {
        super(str -> new HyConnClient(str) {
            @Override
            public void onRequest(ConnRequest request) {
                super.onRequest(request);
                EventSubscriptions.instance.publish(request);
            }
        });
    }

    @Override
    public void onConnect() {}

    @Override
    public ConnRequest createIdentify() {
        return null; // This is only used if identify is called by ServerMasterConnectionManager
    }
}
