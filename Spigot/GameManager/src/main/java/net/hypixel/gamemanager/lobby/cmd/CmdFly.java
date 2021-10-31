package net.hypixel.gamemanager.lobby.cmd;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.util.commands.LobbyCommand;
import org.bukkit.entity.Player;

public class CmdFly extends LobbyCommand<LobbyPlayer<? extends Lobby<?, ?>>, Lobby<?, ?>> {
    public CmdFly(Lobby<? extends GamePlayer, ?> lobby) {
        super(lobby);

        addAlias("fly");
        setAllowConsole(false);

        setPermissionLevel(PermissionLevel.VIP);
    }

    @Override
    protected void perform() {
        Player player = getSpigotPlayer();
        if (player.getAllowFlight()) {
            player.setAllowFlight(false);
            tell("&aTurned off flight!");
        } else {
            player.setAllowFlight(true);
            tell("&aTurned on flight!");
        }
    }
}
