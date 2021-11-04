package net.hypixel.gamemanager.lobby.cmd;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.gamemanager.lobby.items.profile.MenuProfile;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.util.commands.LobbyCommand;
import org.bukkit.entity.Player;

public class CmdProfile extends LobbyCommand<LobbyPlayer<? extends Lobby<?, ?>>, Lobby<? extends GamePlayer, ?>> {
    public CmdProfile(Lobby<? extends GamePlayer, ?> lobby) {
        super(lobby);

        addAlias("profile");

        setPermissionLevel(PermissionLevel.DEFAULT);

        setAllowConsole(false);
    }

    @Override
    protected void perform() {
        Player player = getSpigotPlayer();
        LobbyPlayer<?> pl = getLobby().getPlayerManager().getPlayer(player);
        new MenuProfile(pl).open(player);
    }
}
