package net.hypixel.bedwars.teams;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

@AllArgsConstructor(access = AccessLevel.PACKAGE)
public enum TeamUpgradeType {
    PROTECTION(4, new int[]{4, 8, 12, 16});

    private int max;
    private int[] costs;
}
