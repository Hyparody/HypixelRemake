package net.hypixel.gamemanager.hologram;

import net.hypixel.util.virtualstand.ProximityHologram;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

import java.util.function.Function;

public class HologramLineVirtual extends HologramLine {

    private final ProximityHologram line = new ProximityHologram(48);

    public HologramLineVirtual(Location location) {
        line.init(location);
    }

    @Override
    public void setText(String text) {
        line.setText(text);
    }

    @Override
    public void setText(Player player, String text) {
        line.setText(player, text);
    }

    @Override
    public void setTextProvider(Function<Player, String> textProvider) {
        line.setTextProvider(textProvider);
    }

    @Override
    public ArmorStand getStand() {
        return line.getStand();
    }

    public void tick() {
        line.tick(line.getStand().getLocation());
    }

    @Override
    public void destroy() {
        line.destroy();
    }
}
