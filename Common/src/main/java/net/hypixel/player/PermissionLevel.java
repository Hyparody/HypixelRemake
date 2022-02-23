package net.hypixel.player;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionLevel {
    OWNER('c', "&0&c[OWNER] ", "&cOWNER"),
    ADMIN('c', "&1&c[ADMIN] ", "&cADMIN"),
    MOD('2', "&2[MOD] ", "&2MOD"),
    HELPER('9', "&3&9[HELPER] ", "&9HELPER"),
    YOUTUBER('c', "&4&c[&fYOUTUBE&c] ", "&fYOUTUBE"),
    MVP_PP('6', "&5#m#[MVP#p#++#m#] ", "#m#MVP#p#++"),
    MVP_P('b', "&6&b[MVP#p#+&b] ", "&bMVP#p#+"),
    MVP('b', "&7&b[MVP] ", "&bMVP"),
    VIP_P('a', "&8&a[VIP&6+&a] ", "&aVIP&6+"),
    VIP('a', "&9&a[VIP] ", "&aVIP"),
    DEFAULT('7', "&a&7", "&7Default");

    private char color;
    private String prefix;
    String rankName;

    public boolean inherits(PermissionLevel other) {
        return other.ordinal() >= this.ordinal();
    }
    public boolean isOp() {
        return inherits(ADMIN);
    }

    public static PermissionLevel of(String str) {
        if (str == null) return DEFAULT;

        return valueOf(str);
    }
}
