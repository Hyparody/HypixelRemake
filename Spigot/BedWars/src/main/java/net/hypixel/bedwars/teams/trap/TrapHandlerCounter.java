package net.hypixel.bedwars.teams.trap;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.BedwarsTeam;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TrapHandlerCounter extends TrapHandler {
    public TrapHandlerCounter() {
        super("Counter-Offensive Trap");
    }

    @Override
    public void handle(BedwarsPlayer trapped, BedwarsTeam trapper) {
        trapper.getPlayers().forEach(pl -> {
            if (pl.getPlayer().getLocation().distanceSquared(trapper.getSpawnLocation()) > 625) return;

            Player player = pl.getPlayer();

        });
    }
}
