package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.util.TextUtils;
import net.hypixel.util.commands.PermissionLevel;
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

    private PermissionLevel permissionLevel = PermissionLevel.ADMIN; // TODO: Change this before releasing!!!!

    private PlayerStatsManager statsManager;

    private Meta savedData; // TODO: Make a way to get and store data with mongo

    public HypixelPlayer(Player player) {
        this.id = player.getUniqueId();
        this.player = player;
        this.statsManager = new PlayerStatsManager(this);
    }

    public void update() {
        statsManager.update();
    }

    public String getDisplayName() {
        return player.getName();
    }

    public void saveData() {
        if (savedData == null) {
            savedData = new Meta();
        }

    }

    public void sendMessage(String str) {
        getPlayer().sendMessage(TextUtils.color(str));
    }

    public Meta getStats(String game) {
        return statsManager.getStats(game);
    }

    @Override
    public String toString() {
        return "HypixelPlayer{" +
                "id=" + id +
                '}';
    }
}
