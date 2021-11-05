package net.hypixel.network.master.servermanager.cmd;

import net.hypixel.network.master.servermanager.MasterServerManager;
import net.ultragrav.command.UltraCommand;

public class CmdReloadjars extends UltraCommand {
    private MasterServerManager parent;

    public CmdReloadjars(MasterServerManager parent) {
        this.parent = parent;

        addAlias("reloadjars");
    }

    @Override
    protected void perform() {
        this.parent.jarManager.pullUpdates();
    }
}
