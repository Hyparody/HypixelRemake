package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.util.TextUtils;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.serializer.JsonMeta;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Getter
public abstract class HypixelPlayer {
    private final UUID id;
    private final Player player;
    @Setter
    private HypixelPlayer lastDamager;
    @Setter
    private boolean online;
    @Setter
    private boolean autoSaveQueue = true;

    private PermissionLevel permissionLevel = PermissionLevel.ADMIN; // TODO: Change this before releasing!!!!

    private volatile JsonMeta fullData = new JsonMeta();

    public HypixelPlayer(Player player) {
        this.id = player.getUniqueId();
        this.player = player;
        this.fullData.getRecord().listeners.add((s) -> {

        });
    }

    public void update() {
    }

    public String getDisplayName() {
        return player.getName();
    }

    public void updateData(JsonMeta fullData) {
        JsonMeta old = this.fullData.reduce();
        List<Consumer<String>> listeners = this.fullData.getRecord().listeners;
        fullData.putAll(old);
        this.fullData = fullData;
        this.fullData.getRecord().listeners = listeners;
    }

    public void applyUpdatesToData(JsonMeta updates) {
        fullData.putAll(updates);
    }

    public void saveData() {
        GameManager.instance.savePlayerData(this);
    }

    public void sendMessage(String str) {
        getPlayer().sendMessage(TextUtils.color(str));
    }

    public JsonMeta getStats(String game) {
        return fullData.getOrSet("stats." + game, new JsonMeta());
    }

    public String getName() {
        return player.getName();
    }

    @Override
    public String toString() {
        return "HypixelPlayer{" +
                "id=" + id +
                '}';
    }
}
