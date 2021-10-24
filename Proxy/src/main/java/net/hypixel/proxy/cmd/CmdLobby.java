package net.hypixel.proxy.cmd;

import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.ultragrav.command.provider.EZProvider;
import net.ultragrav.command.provider.impl.EnumProvider;
import net.ultragrav.command.provider.impl.SimpleEnumProvider;

public class CmdLobby extends HypixelCommand {
    public CmdLobby(HyProxy proxy) {
        super(proxy);

        addAliases("lobby", "l", "hub");

        setPermissionLevel(PermissionLevel.DEFAULT);

        parameterBuilder(new EZProvider<>("game", GameTypes.REGISTRY.asMap())).defaultValue(null).build();
    }

    @Override
    protected void perform() {
        GameType gameType = getArgument(0);

        getProxyPlayer().sendToLobby(gameType);
    }
}
