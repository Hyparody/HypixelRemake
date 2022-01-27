package net.hypixel.network.master.servermanager.cmd;

import net.hypixel.network.master.MasterControl;
import net.ultragrav.command.UltraCommand;

public class CmdShutdown extends UltraCommand {
    public CmdShutdown() {
        addAlias("shutdown");
    }

    @Override
    protected void perform() {
        MasterControl.getInstance().shutdown();
    }
}
