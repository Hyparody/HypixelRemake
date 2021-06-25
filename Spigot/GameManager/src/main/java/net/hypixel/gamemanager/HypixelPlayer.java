package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.util.TextUtils;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.serializer.Meta;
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

    private Meta fullData = new Meta(); // TODO: Make a way to get and store data with mongo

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
        if (fullData == null) {
            fullData = new Meta();
        }
        // TODO: Let grav handle mongodb
    }

    public void sendMessage(String str) {
        getPlayer().sendMessage(TextUtils.color(str));
    }

    public Meta getStats(String game) {
        if (fullData.get("stats") == null) {
            fullData.set("stats", new Meta());
        }
        Meta stats = fullData.getMeta("stats");
        if (stats.get(game) == null) {
            stats.set(game, new Meta());
        }
        return stats.getMeta(game);
    }

    @Override
    public String toString() {
        return "HypixelPlayer{" +
                "id=" + id +
                '}';
    }
}
