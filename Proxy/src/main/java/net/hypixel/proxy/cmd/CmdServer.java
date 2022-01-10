package net.hypixel.proxy.cmd;

import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.hypixel.util.FutureUtil;
import net.ultragrav.command.provider.impl.StringProvider;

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
                .thenApply(res -> res.info)
                .thenApply(FutureUtil.nonNull("&cNo such server found!"))
                .thenCompose(info -> getProxy().connection.controller.movePlayerServer(pl.getId(), info))
                .thenAccept(res -> {
                    if (!res.result) {
                        tell("&cAn error occurred!");
                    }
                })
                .exceptionally(FutureUtil.acceptError(this::tell));
    }
}
