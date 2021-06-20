package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public abstract class HypixelPlayer {
    private final UUID id;
    private final Player player;
    @Setter
    private HypixelPlayer lastDamager;
    @Setter
    private boolean online;

    private Meta savedData;

    public HypixelPlayer(Player player) {
        this.id = player.getUniqueId();
        this.player = player;
    }

    public void update() {
    }

    public String getDisplayName() {
        return player.getName();
    }

    public void saveData() {
        if (savedData == null) {
            savedData = new Meta();
        }

    }
}
