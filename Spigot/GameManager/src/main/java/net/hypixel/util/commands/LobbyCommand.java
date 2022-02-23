package net.hypixel.util.commands;

import lombok.Getter;
import net.hypixel.lobby.Lobby;
import net.hypixel.lobby.LobbyPlayer;

@Getter
public abstract class LobbyCommand<T extends LobbyPlayer<? extends L>, L extends Lobby<? extends T, ?>> extends HypixelCommand<T> {
    private L lobby;

    public LobbyCommand(L lobby) {
        super(lobby);

        this.lobby = lobby;
    }
}
