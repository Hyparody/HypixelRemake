package net.hypixel.network.master.connection;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.util.SecuredTCPConnection;
import net.hypixel.network.util.SecuredTCPServer;

public class MasterConnectionListener extends SecuredTCPServer {

    public MasterConnectionListener(int port) {
        super(port);
    }

    @Override
    public void handleConnection(SecuredTCPConnection connection) {
        InstanceConnection conn = new InstanceConnection(connection);
        MasterControl.getInstance().handleConnection(conn);
    }
}
