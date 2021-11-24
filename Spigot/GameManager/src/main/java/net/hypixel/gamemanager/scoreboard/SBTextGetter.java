package net.hypixel.gamemanager.scoreboard;

import net.hypixel.player.HypixelPlayer;
import org.bukkit.entity.Player;

public interface SBTextGetter<T extends HypixelPlayer> {
    String getText(T player);
}
