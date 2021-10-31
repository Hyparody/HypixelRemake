package net.hypixel.network.base.player;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionLevel {
    OWNER('c', "&9&c[OWNER] ", "&cOWNER"),
    ADMIN('c', "&8&c[ADMIN] ", "&cADMIN"),
    MOD('2', "&7&2[MOD] ", "&2MOD"),
    HELPER('9', "&6&9[HELPER] ", "&9HELPER"),
    YOUTUBER('c', "&5&c[&fYOUTUBE&c] ", "&fYOUTUBE"),
    MVP_PP('6', "&4#m#[MVP#p#++#m#] ", "#m#MVP#p#++"),
    MVP_P('b', "&3&b[MVP#p#+&b] ", "&bMVP#p#+"),
    MVP('b', "&2&b[MVP] ", "&bMVP"),
    VIP_P('a', "&1&a[VIP&6+&a] ", "&aVIP&6+"),
    VIP('a', "&0&a[VIP] ", "&aVIP"),
    DEFAULT('7', "&a&7", "&7Default");

    private char color;
    private String prefix;
    String rankName;

    public boolean inherits(PermissionLevel other) {
        return other.ordinal() >= this.ordinal();
    }
}
