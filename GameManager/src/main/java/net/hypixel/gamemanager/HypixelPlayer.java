package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public abstract class HypixelPlayer {
    private final UUID id;
    private final Player player;
    @Setter
    private HypixelPlayer lastDamager;

    public HypixelPlayer(Player player) {
        this.id = player.getUniqueId();
        this.player = player;
    }

    public void update() {
    }

    public String getDisplayName() {
        return player.getName();
    }
}
