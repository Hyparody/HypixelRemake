package net.hypixel.util.entities;

import net.hypixel.gamemanager.GamePlayer;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;

public class PlayerMetaValue extends FixedMetadataValue {
    public PlayerMetaValue(Plugin owningPlugin, GamePlayer value) {
        super(owningPlugin, value);
    }

    public GamePlayer getPlayer() {
        return (GamePlayer) value();
    }
}
