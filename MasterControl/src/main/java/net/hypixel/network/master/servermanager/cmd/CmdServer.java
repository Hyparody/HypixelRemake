package net.hypixel.network.master.servermanager.cmd;

import net.ultragrav.command.UltraCommand;

public class CmdServer extends UltraCommand {
    public CmdServer() {
        addAlias("server");
        addChildren(new CmdServerCreate(),
                new CmdServerDelete(),
                new CmdServerList());
    }
}
