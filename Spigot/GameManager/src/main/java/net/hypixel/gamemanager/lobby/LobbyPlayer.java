package net.hypixel.gamemanager.lobby;

import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.network.base.player.PermissionLevel;
import org.bukkit.entity.Player;

public class LobbyPlayer<L extends Lobby<?, ?>> extends GamePlayer {
    private L parent;

    public boolean visibility = true;

    public LobbyPlayer(Player player, L parent) {
        super(player);
        this.parent = parent;
    }

    @Override
    public void setPermissionLevel(PermissionLevel level) {
        super.setPermissionLevel(level);

        parent.updatePrefix(this);
    }

    @Override
    public void setPlusColor(String str) {
        super.setPlusColor(str);

        parent.updatePrefix(this);
    }

    @Override
    public void setMColor(String str) {
        super.setMColor(str);

        parent.updatePrefix(this);
    }

    public int getMysteryDust() {
        return getData().get("mystery_dust");
    }

    public void setMysteryDust(int dust) {
        getData().set("mystery_dust", dust);
    }

    @Override
    public void update() {
        super.update();

        if (getPlayer().getLocation().getY() < 0) {
            getPlayer().teleport(parent.getMapManager().getData().getSpawn());
        }
    }
}
