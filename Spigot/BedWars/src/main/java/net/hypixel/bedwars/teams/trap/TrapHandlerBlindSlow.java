package net.hypixel.bedwars.teams.trap;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.BedwarsTeam;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TrapHandlerBlindSlow extends TrapHandler {
    public TrapHandlerBlindSlow() {
        super("It's a trap!");
    }

    @Override
    public void handle(BedwarsPlayer trapped, BedwarsTeam trapper) {
        Player bpl = trapped.getPlayer();
        bpl.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 160, 1));
        bpl.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 160, 0));
    }
}
