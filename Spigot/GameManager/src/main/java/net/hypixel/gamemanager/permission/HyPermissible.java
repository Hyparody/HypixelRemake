package net.hypixel.gamemanager.permission;

import net.hypixel.gamemanager.BaseServer;
import net.hypixel.gamemanager.Server;
import net.hypixel.network.base.player.HypixelPlayer;
import net.hypixel.network.base.player.PermissionLevel;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissibleBase;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.ServerOperator;

public class HyPermissible extends PermissibleBase {
    private final Player player;
    private final BaseServer<?> server;
    public HyPermissible(BaseServer<?> server, ServerOperator opable) {
        super(opable);
        this.player = (Player) opable;
        this.server = server;
    }

    @Override
    public boolean isPermissionSet(String name) {
        HypixelPlayer player = server.getPlayerManager().getPlayer(this.player);
        if (player.getPermissionLevel() == PermissionLevel.ADMIN) {
            return true;
        }
        return super.isPermissionSet(name);
    }

    @Override
    public boolean isPermissionSet(Permission perm) {
        return isPermissionSet(perm.getName());
    }

    @Override
    public boolean hasPermission(String inName) {
        HypixelPlayer player = server.getPlayerManager().getPlayer(this.player);
        if (player.getPermissionLevel() == PermissionLevel.ADMIN) {
            return true;
        }
        return super.hasPermission(inName);
    }

    @Override
    public boolean hasPermission(Permission perm) {
        return hasPermission(perm.getName());
    }
}
