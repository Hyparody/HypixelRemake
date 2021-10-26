package net.hypixel.bedwars.teams.trap;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public enum TeamTrap {
    BLIND_SLOW(new TrapHandlerBlindSlow(), "Inflicts Blindness and Slowness", "for 8 seconds!"),
    COUNTER(new TrapHandlerCounter(), "Grants Speed II and Jump Boost", "II for 15 seconds to allied ", "players near your base."),
    ALARM(new TrapHandlerAlarm(), "Reveals invisible players as", "well as their name and team."),
    MINING_FAT(new TrapHandlerMiningFat(), "Inflict Mining Fatigue for 10", "seconds.");

    TrapHandler handler;
    String[] description;

    TeamTrap(TrapHandler handler, String... description) {
        this.handler = handler;
        this.description = description;
    }
}
