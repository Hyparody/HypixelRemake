package net.hypixel.gamemanager.hologram;

import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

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

     public abstract ArmorStand getStand();


    /**
     * Destroys this line.
     */
    public abstract void destroy();
}
