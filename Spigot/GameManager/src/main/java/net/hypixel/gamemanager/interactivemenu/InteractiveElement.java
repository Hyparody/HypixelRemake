package net.hypixel.gamemanager.interactivemenu;

import org.bukkit.entity.Player;

public abstract class InteractiveElement {

    private final Player player;
    private boolean selected = false;

    public InteractiveElement(Player player) {
        this.player = player;
    }

    /**
     * Spawn the element for the player.
     */
    public abstract void spawn();

    /**
     * Destroy the element for the player.
     */
    public abstract void destroy();

    public abstract void update();

    public abstract void setTitle(String title);

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    /**
     * Check if the element is selected.
     */
    public boolean isSelected() {
        return selected;
    }

    public Player getPlayer() {
        return player;
    }

}
