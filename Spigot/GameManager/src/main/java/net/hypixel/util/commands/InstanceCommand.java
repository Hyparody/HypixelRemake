package net.hypixel.util.commands;

import lombok.Getter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.game.Game;

@Getter
public abstract class InstanceCommand<T extends GamePlayer, G extends Game<T, ?, ?>> extends HypixelCommand<T> {
    private G game;

    public InstanceCommand(G game) {
        super(game);

        this.game = game;
    }

    public T getGamePlayer() {
        return game.getPlayerManager().getPlayer(getSender().getUniqueId());
    }
}
