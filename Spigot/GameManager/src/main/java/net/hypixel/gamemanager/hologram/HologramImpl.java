package net.hypixel.gamemanager.hologram;

import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class HologramImpl extends Hologram {

    private final List<HologramLine> hologramLines = new ArrayList<>();
    private Consumer<Player> clickHandler = null;

    public HologramImpl(Location location) {
        super(location);
        EventSubscriptions.instance.subscribe(this, HologramImpl.class);
    }

    public void setClickHandler(Consumer<Player> handler) {
        this.clickHandler = handler;
        if (this.clickHandler != null) {
            //Set all holograms to not markers.
            for (HologramLine line : hologramLines) {
                line.getStand().setMarker(false);
            }
        } else {
            //Set all holograms to markers.
            for (HologramLine line : hologramLines) {
                line.getStand().setMarker(true);
            }
        }
    }

    @Override
    public HologramLine addLine(int index) {
        if (index < 0 || index > hologramLines.size()) {
            return null;
        }
        hologramLines.add(index, new HologramLineImpl(getLineLocation(index)));
        return getLine(index);
    }

    public HologramLine addLine(int index, String text) {
        if (index < 0 || index > hologramLines.size()) {
            return null;
        }
        hologramLines.add(index, new HologramLineImpl(getLineLocation(index)));
        getLine(index).setText(text);

        return getLine(index);
    }

    public HologramLine setLine(int index, String text) {
        //Create null holograms up to index.
        while (hologramLines.size() <= index) {
            hologramLines.add(null);
        }

        if (text == null) return null;

        //Create a new hologram line if it doesn't exist.
        if (hologramLines.get(index) == null) {
            hologramLines.set(index, new HologramLineImpl(getLineLocation(index)));
        }

        //Set the text.
        getLine(index).setText(text);

        return getLine(index);
    }

    @Override
    public HologramLine setLine(Player player, int index, String text) {

        //Create null holograms up to index.
        while (hologramLines.size() <= index) {
            hologramLines.add(null);
        }

        if (text == null) return null;

        //Create a new hologram line if it doesn't exist.
        if (hologramLines.get(index) == null) {
            hologramLines.set(index, new HologramLineImpl(getLineLocation(index)));
        }

        //Set the text.
        getLine(index).setText(player, text);

        return getLine(index);
    }

    @Override
    public HologramLine getLine(int index) {
        return hologramLines.get(index);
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
        for (HologramLine hologramLine : hologramLines) {
            //Remove if non-null.
            if (hologramLine != null) {
                hologramLine.destroy();
            }
        }
        hologramLines.clear();
    }

    public void remove() {
        if (parent != null && parent.getHologram(this.getId()) != null) {
            //This will end up calling remove again, but then go past this if statement.
            parent.removeHologram(this);
            return;
        }
        clear();
        EventSubscriptions.instance.unSubscribe(this, HologramImpl.class);
    }

    /**
     * Gets the location of the line at the given index.
     *
     * @param index The index of the line.
     * @return The location of the line.
     */
    private Location getLineLocation(int index) {
        Location location = getLocation().clone();
        location.setY(location.getY() + (index * getLineSpacing() * (isAddUpwards() ? 1 : -1)));
        return location;
    }

    @EventSubscription
    private void onClick(PlayerInteractEntityEvent event) {
        if (clickHandler == null) return;
        //Check all stands, if there's a match, call click handler.
        for (HologramLine hologramLine : hologramLines) {
            if (hologramLine != null && hologramLine.getStand().getUniqueId().equals(event.getRightClicked().getUniqueId())) {
                clickHandler.accept(event.getPlayer());
                return;
            }
        }

    }
}
