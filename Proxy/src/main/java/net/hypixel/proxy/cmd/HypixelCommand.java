package net.hypixel.proxy.cmd;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.constants.CommandConstants;
import net.hypixel.player.HypixelPlayer;
import net.hypixel.player.PermissionLevel;
import net.hypixel.proxy.HyProxy;
import net.hypixel.proxy.player.ProxyPlayer;
import net.ultragrav.command.exception.CommandException;
import net.ultragrav.command.platform.BungeeCommand;

@Getter
public abstract class HypixelCommand extends BungeeCommand {
    private HyProxy proxy;
    @Setter
    private PermissionLevel permissionLevel = PermissionLevel.ADMIN; // Default to admin to avoid /killdante

    public HypixelCommand(HyProxy parent) {
        this.proxy = parent;
        setRequirePermission(false);

        setHelpHeader(CommandConstants.HELP_HEADER);
        setHelpFormat(CommandConstants.HELP_FORMAT);
        setHelpFooter(CommandConstants.HELP_FOOTER);
    }

    public ProxyPlayer getProxyPlayer() {
        return proxy.getPlayerManager().getPlayer(getBungeePlayer());
    }

    @Override
    protected void preConditions() {
        if (!isPlayer()) {
            return;
        }
        HypixelPlayer pl = proxy.getPlayerManager().getPlayer(getSender().getUniqueId());
        if (pl == null) {
            throw new CommandException("&cNull-player, please relog!");
        }
        if (!pl.getPermissionLevel().inherits(permissionLevel))
            throw new CommandException("&cYou do not have permission to execute that command!");
    }
}
