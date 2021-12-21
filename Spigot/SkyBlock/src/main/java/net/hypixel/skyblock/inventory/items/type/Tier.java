package net.hypixel.skyblock.inventory.items.type;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum Tier {
    COMMON("Common", 'f'),
    UNCOMMON("Uncommon", 'e'),
    RARE("Rare", '9'),
    EPIC("Epic", '5'),
    LEGENDARY("Legendary", '6'),
    MYTHIC("Mythic", 'd'),
    DIVINE("Divine", 'b'),
    SPECIAL("Special", 'c'),
    VERY_SPECIAL("Very Special", 'c');

    public final String cleanName;
    public final char color;

    public String getDisplayName() {
        return '&' + color + "&l" + cleanName;
    }
}

