package net.hypixel.gamemanager.hologram;

import net.hypixel.gamemanager.packet.WrappedPacketUseEntity;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.minecraft.server.v1_12_R1.PacketPlayInUseEntity;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class HologramVirtual extends Hologram {
    private final List<HologramLineVirtual> hologramLines = new ArrayList<>();
    private Consumer<Player> clickHandler = null;

    protected HologramVirtual(Location location) {
        super(location);
        EventSubscriptions.instance.subscribe(this, HologramVirtual.class);
    }

    public void setClickHandler(Consumer<Player> handler) {
        this.clickHandler = handler;
        if (this.clickHandler != null) {
            //Set all holograms to not markers.
            for (HologramLineVirtual line : hologramLines) {
                line.getStand().setMarker(false);
            }
        } else {
            //Set all holograms to markers.
            for (HologramLineVirtual line : hologramLines) {
                line.getStand().setMarker(true);
            }
        }
    }

    protected int ticker = 0;
    public void tick() {
        ticker++;
        hologramLines.forEach(HologramLineVirtual::tick);
    }

    @Override
    public HologramLineVirtual addLine(int index) {
        if (index < 0 || index > hologramLines.size()) {
            return null;
        }
        hologramLines.add(index, new HologramLineVirtual(getLineLocation(index)));
        return getLine(index);
    }

    public HologramLineVirtual addLine(int index, String text) {
        if (index < 0 || index > hologramLines.size()) {
            return null;
        }
        hologramLines.add(index, new HologramLineVirtual(getLineLocation(index)));
        getLine(index).setText(text);

        return getLine(index);
    }

    public HologramLineVirtual setLine(int index, String text) {
        //Create null holograms up to index.
        while (hologramLines.size() <= index) {
            hologramLines.add(null);
        }

        if (text == null) return null;

        //Create a new hologram line if it doesn't exist.
        if (hologramLines.get(index) == null) {
            hologramLines.set(index, new HologramLineVirtual(getLineLocation(index)));
        }

        //Set the text.
        getLine(index).setText(text);

        return getLine(index);
    }

    @Override
    public HologramLineVirtual setLine(Player player, int index, String text) {

        //Create null holograms up to index.
        while (hologramLines.size() <= index) {
            hologramLines.add(null);
        }

        if (text == null) return null;

        //Create a new hologram line if it doesn't exist.
        if (hologramLines.get(index) == null) {
            hologramLines.set(index, new HologramLineVirtual(getLineLocation(index)));
        }

        //Set the text.
        getLine(index).setText(player, text);

        return getLine(index);
    }
    @Override
    public HologramLineVirtual getLine(int index) {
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
        for (HologramLineVirtual line : hologramLines) {
            //Remove if non-null.
            if (line != null) {
                line.destroy();
            }
        }
        hologramLines.clear();
    }
    //Like &HologramImpl but using HologramLineVirtual instead of HologramImpl
    public void remove() {
        if (parent != null && parent.getHologram(this.getId()) != null) {
            //This will end up calling remove again, but then go past this if statement.
            parent.removeHologram(this);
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
        Location location = getLocation().clone();
        location.setY(location.getY() + (index * getLineSpacing() * (isAddUpwards() ? 1 : -1)));
        return location;
    }

    private static final Field EID_FIELD;
    static {
        try {
            EID_FIELD = PacketPlayInUseEntity.class.getDeclaredField("a");
            EID_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    @EventSubscription
    private void onClick(WrappedPacketUseEntity event) {
        if (clickHandler == null) return;

        PacketPlayInUseEntity packet = event.packet;

        /* Get the entity id from field 'a' in the packet */
        int entityId;
        try {
            EID_FIELD.setAccessible(true);
            entityId = EID_FIELD.getInt(packet);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        //Check all stands, if there's a match, call click handler.
        for (HologramLineVirtual hologramLine : hologramLines) {
            if (hologramLine != null && hologramLine.getStand().getEntityId() == entityId) {
                clickHandler.accept(event.player);
                return;
            }
        }

    }

}
