package net.hypixel.bedwars.teams.trap;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.bedwars.BedwarsPlayer;
import net.hypixel.bedwars.teams.BedwarsTeam;

@AllArgsConstructor
public abstract class TrapHandler {
    @Getter
    private String name;

    public abstract void handle(BedwarsPlayer trapped, BedwarsTeam trapper);
    public void sendAlert(BedwarsTeam team) {
        team.broadcastTitle("&cTRAP TRIGGERED!", "&fYour " + name + " has been set off!");
        team.broadcast("&c&l" + name + " was set off!");
    }
}
