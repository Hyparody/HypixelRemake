package net.hypixel.gamemanager.lobby;

import net.hypixel.gamemanager.GameManager;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.player.PermissionLevel;
import org.bukkit.Bukkit;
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
        return getData().getOrSet("mystery_dust", 0);
    }

    public void setMysteryDust(int dust) {
        getData().set("mystery_dust", dust);
    }

    public void toggleVisibility() {
        this.visibility = !this.visibility;

        Party party = parent.partyManager.byPlayer(getId());
        for (LobbyPlayer<?> pl : parent.getPlayerManager().getPlayers()) {
            if (this.visibility || party.players.containsKey(pl.getId())) {
                getPlayer().showPlayer(GameManager.instance, pl.getPlayer());
            } else {
                getPlayer().getPlayer().hidePlayer(GameManager.instance, pl.getPlayer());
            }
        }
    }

    @Override
    public void update() {
        super.update();

        if (getPlayer().getLocation().getY() < 0) {
            getPlayer().teleport(parent.getMapManager().getData().getSpawn());
        }
    }
}
