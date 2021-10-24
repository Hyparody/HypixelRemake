package net.hypixel.util.commands;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.network.base.player.PermissionLevel;
import net.ultragrav.command.exception.CommandException;
import net.ultragrav.command.platform.SpigotCommand;

@Getter
public abstract class InstanceCommand<T extends GamePlayer, G extends Game<T, ?, ?>> extends HypixelCommand<T> {
    private G game;

    public InstanceCommand(G game) {
        super(game);

        this.game = game;
    }
}
