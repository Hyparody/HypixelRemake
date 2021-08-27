package net.hypixel.util.commands;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.network.base.player.PermissionLevel;
import net.ultragrav.command.exception.CommandException;
import net.ultragrav.command.platform.SpigotCommand;

@Getter
public abstract class HypixelCommand<G extends Game<?, ?, ?>> extends SpigotCommand {
    private G game;
    @Setter
    private PermissionLevel permissionLevel = PermissionLevel.ADMIN; // Default to admin to avoid /killdante

    public HypixelCommand(G game) {
        this.game = game;
        setRequirePermission(false);
    }

    @Override
    protected void preConditions() {
        if (!isPlayer()) {
            return;
        }
        GamePlayer pl = getGame().getPlayerManager().getPlayer(getSender().getUniqueId());
        if (pl == null) {
            throw new CommandException("&cNull-player, please relog!");
        }
        if (!pl.getPermissionLevel().inherits(permissionLevel))
            throw new CommandException("&cYou do not have permission to execute that command!");
    }
}
