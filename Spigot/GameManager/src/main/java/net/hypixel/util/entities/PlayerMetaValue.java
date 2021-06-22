package net.hypixel.util.entities;

import net.hypixel.gamemanager.HypixelPlayer;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;

public class PlayerMetaValue extends FixedMetadataValue {
    public PlayerMetaValue(Plugin owningPlugin, HypixelPlayer value) {
        super(owningPlugin, value);
    }

    public HypixelPlayer getPlayer() {
        return (HypixelPlayer) value();
    }
}
