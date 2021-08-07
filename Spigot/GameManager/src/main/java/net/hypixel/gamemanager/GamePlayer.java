package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.player.HypixelPlayer;
import net.hypixel.util.TextUtils;
import net.hypixel.util.commands.PermissionLevel;
import net.ultragrav.serializer.JsonMeta;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Getter
public abstract class GamePlayer extends HypixelPlayer {
    private final Player player;
    @Setter
    private GamePlayer lastDamager;
    @Setter
    private boolean online;
    @Setter
    private boolean autoSaveQueue = true;

    private PermissionLevel permissionLevel = PermissionLevel.ADMIN; // TODO: Change this before releasing!!!!

    public GamePlayer(Player player) {
        super(player.getUniqueId(), player.getName(), new JsonMeta());
        this.player = player;
    }

    public void update() {
    }

    public String getDisplayName() {
        return player.getName();
    }

    public void sendMessage(String str) {
        getPlayer().sendMessage(TextUtils.color(str));
    }

    public JsonMeta getStats(String game) {
        return getData().getOrSet("stats." + game, new JsonMeta());
    }

    public String getName() {
        return player.getName();
    }

    @Override
    public String toString() {
        return "HypixelPlayer{" +
                "id=" + getId() +
                '}';
    }
}
