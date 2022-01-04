package net.hypixel.proxy.cmd;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.command.provider.impl.StringProvider;

import java.util.UUID;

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

        getProxy().connection.controller.playerLookup(player, null)
                .queue().thenAccept(res -> {
            if (res.playerInfo == null) {
                tell("&cThat player is not online.");
                return;
            }
            UUID id = res.playerInfo.id;
            getProxy().connection.controller.getPlayerServer(id)
                    .queue().thenAccept(res2 -> {
               tell("&a" + res.playerInfo.name + " is on " + res2.server.name);
            });
        });
    }
}
