package net.hypixel.gamemanager.cmd;

import net.hypixel.gamemanager.BaseServer;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.util.commands.HypixelCommand;
import net.hypixel.util.commands.InstanceCommand;
import net.hypixel.network.base.player.PermissionLevel;
import net.ultragrav.command.provider.impl.SimpleEnumProvider;
import net.ultragrav.command.provider.impl.spigot.PlayerProvider;
import org.bukkit.entity.Player;

public class CmdSetrank extends HypixelCommand<GamePlayer> {
    public CmdSetrank(BaseServer<? extends GamePlayer> server) {
        super(server);

        addAlias("setrank");

        setPermissionLevel(PermissionLevel.ADMIN);

        // We might want to have a provider that tab completes only online players, but recognizes any player that has ever joined
        parameterBuilder(PlayerProvider.getInstance()).build(); // TODO: Custom player provider to allow for cross-server online identification?
        parameterBuilder(new SimpleEnumProvider<>("rank", PermissionLevel.class)).build();
    }

    @Override
    protected void perform() {
        Player target = getArgument(0);
        PermissionLevel level = getArgument(1);

        GamePlayer player = getServer().getPlayerManager().getPlayer(target.getUniqueId());
        player.setPermissionLevel(level);
    }
}
