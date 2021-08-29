package net.hypixel.util.commands;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.network.base.player.HypixelPlayer;
import net.hypixel.network.base.player.PermissionLevel;
import net.ultragrav.command.exception.CommandException;
import net.ultragrav.command.platform.SpigotCommand;

import java.util.UUID;
import java.util.function.Function;

@Getter
public abstract class HypixelCommand extends SpigotCommand {
    private Function<UUID, HypixelPlayer> getPlayer;
    @Setter
    private PermissionLevel permissionLevel = PermissionLevel.ADMIN; // Default to admin to avoid /killdante

    public HypixelCommand(Function<UUID, HypixelPlayer> getPlayer) {
        this.getPlayer = getPlayer;
        setRequirePermission(false);
    }

    @Override
    protected void preConditions() {
        if (!isPlayer()) {
            return;
        }
        HypixelPlayer pl = getPlayer.apply(getSender().getUniqueId());
        if (pl == null) {
            throw new CommandException("&cNull-player, please relog!");
        }
        if (!pl.getPermissionLevel().inherits(permissionLevel))
            throw new CommandException("&cYou do not have permission to execute that command!");
    }
}
