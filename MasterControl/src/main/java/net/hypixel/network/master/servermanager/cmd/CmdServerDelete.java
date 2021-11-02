package net.hypixel.network.master.servermanager.cmd;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.proxymanager.Proxy;
import net.ultragrav.command.Parameter;
import net.ultragrav.command.UltraCommand;
import net.ultragrav.command.provider.impl.StringProvider;

public class CmdServerDelete extends UltraCommand {
    public CmdServerDelete() {
        addAlias("delete");
        addParameter(Parameter.builder(StringProvider.getInstance()).name("name").build());
    }

    @Override
    protected void perform() {
        String name = getArgument(0);
        Instance instance = MasterControl.getInstance().balanceManager.getInstance(name);
        if (instance != null) {
            return;
        }
        Proxy proxy = MasterControl.getInstance().proxyManager.getProxy(name);
        if (proxy != null) {
            return;
        }
    }
}
