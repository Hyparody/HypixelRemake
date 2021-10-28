package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.player.HypixelPlayer;
import net.hypixel.util.TextUtils;
import net.ultragrav.serializer.JsonMeta;
import org.bukkit.entity.Player;

@Getter
public abstract class GamePlayer extends HypixelPlayer {
    @Setter
    private Player player;
    @Setter
    private GamePlayer lastDamager;
    @Setter
    private boolean online;
    @Setter
    private boolean autoSaveQueue = true;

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
