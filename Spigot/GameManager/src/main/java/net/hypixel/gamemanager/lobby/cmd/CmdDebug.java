package net.hypixel.gamemanager.lobby.cmd;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.util.commands.LobbyCommand;
import org.bukkit.entity.Player;

public class CmdDebug extends LobbyCommand<LobbyPlayer<? extends Lobby<?, ?>>, Lobby<? extends GamePlayer, ?>> {
    public CmdDebug(Lobby<? extends GamePlayer, ?> lobby) {
        super(lobby);

        addAlias("debug");

        setPermissionLevel(PermissionLevel.ADMIN);
    }

    @Override
    protected void perform() {
        getLobby().getMap().create();
    }
}
