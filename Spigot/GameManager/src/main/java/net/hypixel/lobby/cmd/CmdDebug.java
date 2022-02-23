package net.hypixel.lobby.cmd;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.lobby.Lobby;
import net.hypixel.lobby.LobbyPlayer;
import net.hypixel.player.PermissionLevel;
import net.hypixel.util.commands.LobbyCommand;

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
