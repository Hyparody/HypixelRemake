package net.hypixel.proxy.cmd;

import net.hypixel.network.base.connection.packet.balance.request.RequestEnterMatchMaker;
import net.hypixel.network.base.connection.packet.balance.request.RequestQueuePlayer;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameModes;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.command.provider.EZProvider;

public class CmdPlay extends HypixelCommand {
    public CmdPlay(HyProxy proxy) {
        super(proxy);

        setPermissionLevel(PermissionLevel.DEFAULT);

        parameterBuilder(new EZProvider<>("game", GameModes.REGISTRY.asMap())).defaultValue(null).build();
    }

    @Override
    protected void perform() {
        GameMode mode = getArgument(0);

        getProxy().connection.controller.queuePlayer(getSender().getUniqueId(), mode).queue().thenAccept(res -> {

        });
    }
}
