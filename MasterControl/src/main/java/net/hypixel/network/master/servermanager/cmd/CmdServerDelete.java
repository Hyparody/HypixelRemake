package net.hypixel.network.master.servermanager.cmd;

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

    }
}
