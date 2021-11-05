package net.hypixel.network.master.servermanager.cmd;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.Server;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.UltraCommand;
import net.ultragrav.command.provider.impl.StringProvider;

public class CmdServerDelete extends UltraCommand {
    public CmdServerDelete() {
        addAlias("shutdown");
        addParameter(Parameter.builder(StringProvider.getInstance()).name("name").build());
    }

    @Override
    protected void perform() {
        String name = getArgument(0);
        Server server;
        server = MasterControl.getInstance().balanceManager.getInstance(name);
        if (server == null)
            server = MasterControl.getInstance().proxyManager.getProxy(name);
        if (server == null)
            server = MasterControl.getInstance().lobbyManager.getLobby(name);

        if (server != null) {
            server.shutdown("Shutdown by the hand of God.");
        }
    }
}
