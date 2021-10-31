package net.hypixel.util.commands;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.network.base.player.PermissionLevel;
import net.ultragrav.command.exception.CommandException;
import net.ultragrav.command.platform.SpigotCommand;

@Getter
public abstract class LobbyCommand<T extends LobbyPlayer<? extends L>, L extends Lobby<? extends T, ?>> extends HypixelCommand<T> {
    private L lobby;

    public LobbyCommand(L lobby) {
        super(lobby);

        this.lobby = lobby;
    }
}
