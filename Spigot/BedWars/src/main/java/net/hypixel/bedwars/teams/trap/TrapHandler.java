package net.hypixel.bedwars.teams.trap;

import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.BedwarsTeam;

public abstract class TrapHandler {
    public abstract void handle(BedwarsPlayer trapped, BedwarsTeam trapper);
    public void sendAlert(BedwarsTeam team) {
        team.broadcastTitle("Your&c trap&f was triggered!", "Defend your bed!");
    }
}
