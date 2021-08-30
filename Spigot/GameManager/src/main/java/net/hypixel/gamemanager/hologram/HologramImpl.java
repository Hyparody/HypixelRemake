package net.hypixel.gamemanager.hologram;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public class HologramImpl extends Hologram {

    private final List<HologramLine> hologramLines = new ArrayList<>();

    public HologramImpl(Location location) {
        super(location);
    }

    public void addLine(int index, String text) {
        if (index < 0 || index > hologramLines.size()) {
            return;
        }
        hologramLines.add(index, new HologramLineImpl(getLineLocation(index)));
    }

    public void setLine(int index, String text) {
        if (index < 0 || index > hologramLines.size()) {
            return;
        }
        //Check for one, update text if it exist.
        if (hologramLines.size() > index) {
            hologramLines.get(index).setText(text);
        } else {
            //Add a new line.
            addLine(index, text);
        }
    }

    public void removeLine(int index) {
        if (index < 0 || index > hologramLines.size()) {
            return;
        }
        hologramLines.remove(index);
    }

    public int getNumLines() {
        return hologramLines.size();
    }

    public void clear() {
        hologramLines.clear();
    }

    public void remove() {
        if (parent != null && parent.getHologram(this.getId()) != null) {
            //This will end up calling remove again, but then go past this if statement.
            parent.removeHologram(this);
            return;
        }
        clear();
    }

    /**
     * Gets the location of the line at the given index.
     *
     * @param index The index of the line.
     * @return The location of the line.
     */
    private Location getLineLocation(int index) {
        Location location = getLocation();
        location.setY(location.getY() + index * getLineSpacing());
        return location;
    }
}
