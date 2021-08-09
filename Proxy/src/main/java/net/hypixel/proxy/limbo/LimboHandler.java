package net.hypixel.proxy.limbo;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class LimboHandler {
    public static void afk(ProxiedPlayer player) {
        player.connectToLimbo(() -> player.sendMessage(TextComponent.fromLegacyText("This will send you back to the lobby corresponding to your last played gamemode")));
    }
}
