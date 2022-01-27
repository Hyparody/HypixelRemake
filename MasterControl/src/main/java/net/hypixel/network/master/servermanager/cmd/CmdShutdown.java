package net.hypixel.network.master.servermanager.cmd;

import net.hypixel.network.master.servermanager.MasterServerManager;
import net.hypixel.network.master.servermanager.ServerManager;
import net.hypixel.network.packet.basic.request.RequestServerShutdown;
import net.ultragrav.command.UltraCommand;

public class CmdShutdown extends UltraCommand {
    MasterServerManager parent;

    public CmdShutdown(MasterServerManager parent) {
        this.parent = parent;

        addAlias("shutdown");
    }

    @Override
    protected void perform() {
        RequestServerShutdown req = new RequestServerShutdown("Full shutdown");
        for (ServerManager serverManager : this.parent.getServerManagers()) {
            serverManager.connection.request(req);
        }

        System.exit(0);
    }
}
