package net.hypixel.proxy.cmd;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.util.FutureUtil;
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

        getProxy().connection.controller.playerLookup(player, null)
                .thenApply(res -> res.playerInfo)
                .thenApply(FutureUtil.nonNull("&cThat player is not online."))
                .thenCompose(FutureUtil.composeKeep(info -> getProxy().connection.controller.getPlayerServer(info.id)))
                .thenAccept(pair -> tell("&a" + pair.getLeft().name + " is on " + pair.getRight().server.name))
                .exceptionally(FutureUtil.acceptError(this::tell));
    }
}
