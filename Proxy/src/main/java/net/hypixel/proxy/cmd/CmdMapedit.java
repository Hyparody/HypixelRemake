package net.hypixel.proxy.cmd;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.ultragrav.command.provider.impl.StringProvider;

public class CmdMapedit extends HypixelCommand {
    public CmdMapedit(HyProxy proxy) {
        super(proxy);

        addAliases("mapedit");

        setPermissionLevel(PermissionLevel.ADMIN);
        setAllowConsole(false);

        parameterBuilder(StringProvider.getInstance()).name("map").build();
    }

    @Override
    protected void perform() {
        ProxyPlayer pl = getProxyPlayer();
        String map = getArgument(0);

        getProxy().connection.controller.mapEdit(map, pl.getId()).queue();
    }
}
