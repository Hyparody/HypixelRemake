package net.hypixel.gamemanager.hologram;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

public abstract class Hologram {

    protected HologramManager parent;
    private double lineSpacing = 0.3D;
    private final Location location;
    private boolean addUpwards = false;

    private final UUID id = UUID.randomUUID();

    protected Hologram(Location location) {
        this.location = location;
    }

    /**
     * Get the id of this hologram.
     * @return The id of this hologram.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Get the location of this hologram.
     * @return The location of this hologram.
     */
    public Location getLocation() {
        return location;
    }

    public boolean isAddUpwards() {
        return addUpwards;
    }

    public void setAddUpwards(boolean addUpwards) {
        this.addUpwards = addUpwards;
    }

    /**
     * Get the line spacing of this hologram.
     * @return The line spacing of this hologram.
     */
    public double getLineSpacing() {
        return lineSpacing;
    }

    /**
     * Set the line spacing of this hologram.
     * @param lineSpacing The line spacing of this hologram.
     */
    public void setLineSpacing(double lineSpacing) {
        this.lineSpacing = lineSpacing;
    }

    /**
     * Get the parent hologram manager of this hologram.
     * @return The parent hologram manager of this hologram.
     */
    public HologramManager getParent() {
        return parent;
    }

    /**
     * Add a line to this hologram.
     */
    public HologramLine addLine(String text) {
        return addLine(getNumLines(), text);
    }

    public HologramLine addLine() {
        return addLine(getNumLines());
    }

    public abstract HologramLine addLine(int index);

    /**
     * Add a line at the specified index. The index may be from 0 - {@link #getNumLines()} inclusive.
     *
     * @param index The index to add the line at.
     * @param text  The text of the line to add.
     * @return The line created.
     */
    public abstract HologramLine addLine(int index, String text);

    /**
     * Set the text of the line at the specified index. The index may be from 0 - {@link #getNumLines()} inclusive.
     *
     * @param index The index of the line to set.
     * @param text  The text to set the line to.
     * @return The line set.
     */
    public abstract HologramLine setLine(int index, String text);

    /**
     * Set the text at a line for a specific player.
     * @param player The player to set the text for.
     * @param text The text to set to.
     * @return The line set.
     */
    public abstract HologramLine setLine(Player player, int index, String text);


    /**
     * Get the line at an index. The index may be from 0 - {@link #getNumLines()} exclusive.
     *
     * @param index The index of the line to get.
     * @return The line at the specified index.
     */
    public abstract HologramLine getLine(int index);

    /**
     * Remove the line at the specified index. The index may be from 0 - {@link #getNumLines()} exclusive.
     *
     * @param index The index of the line to remove.
     */
    public abstract void removeLine(int index);
    /**
     * Get the number of lines in this hologram.
     *
     * @return The number of lines in this hologram.
     */
    public abstract int getNumLines();
    /**
     * Clear all lines in this hologram.
     */
    public abstract void clear();
    /**
     * Remove this hologram from the parent and clear lines.
     */
    public abstract void remove();

    protected void tick() {}
}
