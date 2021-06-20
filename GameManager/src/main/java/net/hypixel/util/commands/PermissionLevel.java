package net.hypixel.util.commands;

public enum PermissionLevel {
    ADMIN,
    MOD,
    HELPER,
    YOUTUBER,
    MVP_PP,
    MVP_P,
    MVP,
    VIP_P,
    VIP,
    DEFAULT;

    public boolean inherits(PermissionLevel other) {
        return other.ordinal() >= this.ordinal();
    }
}
