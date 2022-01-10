package net.hypixel.proxy.cmd;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.command.provider.impl.StringProvider;
import net.ultragrav.command.wrapper.sender.UltraSender;

import java.util.List;

public class CmdMaster extends HypixelCommand {
    public CmdMaster(HyProxy proxy) {
        super(proxy);

        addAliases("master");

        setPermissionLevel(PermissionLevel.ADMIN);
        setAllowConsole(false);

        parameterBuilder(StringProvider.getInstance()).name("command").varArg(true).build();
    }

    @Override
    protected void perform() {
        List<String> cmd = getArgument(0);

        getProxy().connection.controller.masterCommand(getSender().getUniqueId(), String.join(" ", cmd));
    }

    @Override
    public List<String> getTabCompletions(UltraSender sender, List<String> args) {
        return getProxy().connection.controller.masterCommandTabComplete(sender.getUniqueId(), String.join(" ", args))
                .join().completions;
    }
}
