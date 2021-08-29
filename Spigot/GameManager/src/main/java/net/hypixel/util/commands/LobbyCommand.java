package net.hypixel.util.commands;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.network.base.player.PermissionLevel;
import net.ultragrav.command.exception.CommandException;
import net.ultragrav.command.platform.SpigotCommand;

@Getter
public abstract class LobbyCommand<L extends Lobby<?, ?>> extends HypixelCommand {
    private L lobby;

    public LobbyCommand(L lobby) {
        super(lobby.getPlayerManager()::getPlayer);

        this.lobby = lobby;
    }
}
