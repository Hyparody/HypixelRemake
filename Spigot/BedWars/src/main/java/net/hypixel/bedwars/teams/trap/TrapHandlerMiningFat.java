package net.hypixel.bedwars.teams.trap;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.BedwarsTeam;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TrapHandlerMiningFat extends TrapHandler {
    public TrapHandlerMiningFat() {
        super("Miner Fatigue Trap");
    }

    @Override
    public void handle(BedwarsPlayer trapped, BedwarsTeam trapper) {
        Player bpl = trapped.getPlayer();
        bpl.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, 200, 0));
    }
}
