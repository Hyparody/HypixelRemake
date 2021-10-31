package net.hypixel.gamemanager.hologram;

import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

import java.util.function.Function;

public abstract class HologramLine {
    /**
     * Sets the text of this line.
     * @param text The text to set.
     */
    public abstract void setText(String text);

    /**
     * Set the text displayed for a specific player.
     */
     public abstract void setText(Player player, String text);

    /**
     * If this type of line supports it, the provided function will be used
     * to compute the initial text for when a player comes into the range
     * of this line.
     */
    public abstract void setTextProvider(Function<Player, String> textProvider);

     public abstract ArmorStand getStand();


    /**
     * Destroys this line.
     */
    public abstract void destroy();
}
