package net.hypixel.bedwars.teams.trap;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TeamTrap {
//    GLASSES_NEEDINATOR,
//    COUNTER_STRIKE,
    RINGADINGDING(new TrapHandlerRingadingding());
//    SLOTH_POTION;

    TrapHandler handler;
}
