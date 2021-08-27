package net.hypixel.network.base.player;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PermissionLevel {
    ADMIN('c', "&c[ADMIN]"),
    MOD('2', "&2[MOD]"),
    HELPER('9', "&9[HELPER]"),
    YOUTUBER('c', "&c[&fYOUTUBE&c]"),
    MVP_PP('6', "#m#[MVP#p#++#m#]"),
    MVP_P('b', "&b[MVP#p#+&b]"),
    MVP('b', "&b[MVP]"),
    VIP_P('a', "&a[VIP&6+&a]"),
    VIP('a', "&a[VIP]"),
    DEFAULT('7', "");

    private char color;
    private String prefix;

    public boolean inherits(PermissionLevel other) {
        return other.ordinal() >= this.ordinal();
    }
}
