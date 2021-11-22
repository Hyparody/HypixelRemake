package net.hypixel.proxy.cmd;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.ultragrav.command.provider.impl.StringProvider;

public class CmdFind extends HypixelCommand {
    public CmdFind(HyProxy proxy) {
        super(proxy);

        addAliases("find");

        setPermissionLevel(PermissionLevel.ADMIN);

        parameterBuilder(StringProvider.getInstance()).name("player").build();
    }

    @Override
    protected void perform() {
        String player = getArgument(0);

//        getProxy().connection.controller.playerLookup()
        // TODO: Request to get player's current server
    }
}
