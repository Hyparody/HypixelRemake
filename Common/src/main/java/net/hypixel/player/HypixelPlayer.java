package net.hypixel.player;

import lombok.Getter;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.player.levelling.HypixelLevel;
import net.ultragrav.chat.formatting.TextColor;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public abstract class HypixelPlayer {
    private final UUID id;
    private final String name;

    @Getter
    private PermissionLevel permissionLevel = PermissionLevel.DEFAULT;

    private volatile JsonMeta data;
    protected HypixelPlayerManager<?> manager = null;

    public HypixelPlayer(UUID id, String name, JsonMeta data) {
        this.id = id;
        this.name = name;

        //Use records.
        data.setMarkDirtyByDefaultRecursive(true);
        this.data = data;

        data.getRecord().listeners.add((s) -> {
            if (manager != null) {
                manager.queueSave(this);
            }
        });

        updateFields(data);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public JsonMeta getData() {
        return data;
    }

    protected JsonMeta getAndClearUpdatedData() {
        data.getLock().lock();
        JsonMeta reduced = data.reduce();
        data.getRecord().clear();
        data.getLock().unlock();
        return reduced;
    }

    public void updateData(JsonMeta fullData) {
        JsonMeta old = this.data.reduce();
        List<Consumer<String>> listeners = this.data.getRecord().listeners;
        fullData.putAll(old);
        fullData.setMarkDirtyByDefaultRecursive(true);
        this.data = fullData;
        this.data.getRecord().listeners = listeners;

        updateFields(this.data);
    }

    public void applyUpdatesToData(JsonMeta updates) {
        updateFields(updates);
        data.putAll(updates, false);
    }

    public void updateFields(JsonMeta meta) {
        if (meta.has("rank")) {
            this.permissionLevel = PermissionLevel.valueOf(meta.get("rank"));
        }
    }

    public void setPermissionLevel(PermissionLevel level) {
        this.permissionLevel = level;
        this.data.set("rank", level.name());
    }

    public String getPlusColor() {
        return this.data.getOrSet("rankPlusColor", "RED");
    }

    public String getMColor() {
        return this.data.getOrSet("monthlyRankColor", "GOLD");
    }

    public void setPlusColor(String str) {
        this.data.set("rankPlusColor", str);
    }

    public void setMColor(String str) {
        this.data.set("monthlyRankColor", str);
    }

    public String getRankName() {
        return permissionLevel.rankName
                .replaceAll("#m#", "&" + TextColor.valueOf(getMColor()).getCode())
                .replaceAll("#p#", "&" + TextColor.valueOf(getPlusColor()).getCode());
    }

    public String getPrefix() {
        return permissionLevel.getPrefix()
                .replaceAll("#m#", "&" + TextColor.valueOf(getMColor()).getCode())
                .replaceAll("#p#", "&" + TextColor.valueOf(getPlusColor()).getCode());
    }

    public long getNetworkExp() {
        return this.data.getOrSet("networkExp", 0L);
    }

    public int getNetworkLevel() {
        return HypixelLevel.getLevel(getNetworkExp());
    }

    public float getNetworkLevelExact() {
        return HypixelLevel.getExactLevel(getNetworkExp());
    }

    public GameType getLastLobby() {
        String lastGame = getData().get("mostRecentGameType");
        return lastGame == null ? null : GameTypes.REGISTRY.get(lastGame);
    }
}
