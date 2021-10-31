package net.hypixel.gamemanager.lobby.cmd;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.util.commands.LobbyCommand;
import org.bukkit.entity.Player;

public class CmdSpawn extends LobbyCommand<LobbyPlayer<? extends Lobby<?, ?>>, Lobby<?, ?>> {
    public CmdSpawn(Lobby<? extends GamePlayer, ?> lobby) {
        super(lobby);

        addAlias("spawn");
        setAllowConsole(false);

        setPermissionLevel(PermissionLevel.DEFAULT);
    }

    @Override
    protected void perform() {
        Player player = getSpigotPlayer();
        player.teleport(getLobby().getMapManager().getLoadedMapData().getSpawn());
    }
}
