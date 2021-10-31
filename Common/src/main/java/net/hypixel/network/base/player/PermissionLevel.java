package net.hypixel.network.base.player;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionLevel {
    OWNER('c', "&c[OWNER] ", "&cOWNER"),
    ADMIN('c', "&c[ADMIN] ", "&cADMIN"),
    MOD('2', "&2[MOD] ", "&2MOD"),
    HELPER('9', "&9[HELPER] ", "&9HELPER"),
    YOUTUBER('c', "&c[&fYOUTUBE&c] ", "&fYOUTUBE"),
    MVP_PP('6', "#m#[MVP#p#++#m#] ", "#m#MVP#p#++"),
    MVP_P('b', "&b[MVP#p#+&b] ", "&bMVP#p#+"),
    MVP('b', "&b[MVP] ", "&bMVP"),
    VIP_P('a', "&a[VIP&6+&a] ", "&aVIP&6+"),
    VIP('a', "&a[VIP] ", "&aVIP"),
    DEFAULT('7', "&7", "&7Default");

    private char color;
    private String prefix;
    String rankName;

    public boolean inherits(PermissionLevel other) {
        return other.ordinal() >= this.ordinal();
    }
}
