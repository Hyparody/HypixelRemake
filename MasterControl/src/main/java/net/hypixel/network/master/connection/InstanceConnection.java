package net.hypixel.network.master.connection;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnection;
import net.hypixel.network.base.connection.RequestKeepAlive;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.util.SecuredTCPConnection;

public class InstanceConnection extends HyConnection {
    public Instance parent;
    public long lastKeepAlive = System.currentTimeMillis();

    public InstanceConnection(SecuredTCPConnection connection) {
        this.connection = connection;
    }

    public void sendKeepAlive() {
        request(new RequestKeepAlive());
    }

    @Override
    public void onRequest(ConnRequest request) {
        if(request instanceof RequestKeepAlive) {
            lastKeepAlive = System.currentTimeMillis();
            return;
        }

        RequestSubscriptions.getInstance().call(parent, request);
    }
}
