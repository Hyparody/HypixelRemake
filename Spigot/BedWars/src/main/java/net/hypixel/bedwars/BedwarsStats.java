package net.hypixel.bedwars;

import net.hypixel.gamemanager.stats.GameStat;
import net.hypixel.gamemanager.stats.GameStats;

public class BedwarsStats extends GameStats {
    public GameStat<Integer> kills = create("kills", 0);
    public GameStat<Integer> finalKills = create("final_kills", 0);
    public GameStat<Integer> bedsBroken = create("beds_broken", 0);
}
