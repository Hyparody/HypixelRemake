package net.hypixel.proxy.cmd;

import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameModes;
import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.ultragrav.command.provider.EZProvider;
import net.ultragrav.command.provider.impl.StringProvider;
import net.ultragrav.command.wrapper.chat.TextUtil;

public class CmdServer extends HypixelCommand {
    public CmdServer(HyProxy proxy) {
        super(proxy);

        addAliases("server");

        setPermissionLevel(PermissionLevel.ADMIN);
        setAllowConsole(false);

        parameterBuilder(StringProvider.getInstance()).name("server").build();
    }

    @Override
    protected void perform() {
        ProxyPlayer pl = getProxyPlayer();
        String server = getArgument(0);

        getProxy().connection.controller.getServer(server)
                .queue().thenAccept(res -> {
                    if (res.info == null) {
                        tell("&cNo such server found!");
                    } else {
                        getProxy().connection.controller.movePlayerServer(pl.getId(), res.info)
                                .queue().thenAccept(res2 -> {
                                    if (!res2.result) {
                                        tell("&cAn error occurred!");
                                    }
                        });
                    }
        });
    }
}
