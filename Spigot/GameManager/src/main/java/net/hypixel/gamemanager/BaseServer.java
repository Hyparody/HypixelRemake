package net.hypixel.gamemanager;

import net.hypixel.config.server.ServerConfig;
import net.hypixel.player.PermissionLevel;
import net.md_5.bungee.api.chat.BaseComponent;
import net.ultragrav.chat.builder.ChatBuilder;
import net.ultragrav.chat.components.Component;
import net.ultragrav.chat.components.TextComponent;
import net.ultragrav.chat.converters.BungeeConverter;
import net.ultragrav.chat.formatting.TextColor;

public interface BaseServer<T extends GamePlayer> {
    GamePlayerManager<T> getPlayerManager();

    ServerConfig config();

    default void doChat(T player, String chat) {
        BaseComponent comp = BungeeConverter.INSTANCE.convert(formatChat(player, chat));
        for (T pl : getPlayerManager().getPlayers()) {
            pl.getPlayer().spigot().sendMessage(comp);
        }
    }

    default Component formatChat(T player, String chat) {
        return new ChatBuilder()
                .addText(getChatDisplayName(player))
                .addText("&f: ")
                .addComponent(TextComponent.builder(chat)
                        .color(player.getPermissionLevel() == PermissionLevel.DEFAULT ? TextColor.GRAY : TextColor.WHITE)
                        .build()
                ).build();
    }

    default String getChatDisplayName(T player) {
        return player.getPrefix() + player.getName();
    }
}
