package net.hypixel.lobby;

import net.hypixel.lobby.lobbies.bedwars.BedwarsLobby;
import net.hypixel.lobby.lobbies.main.MainLobby;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class Lobbies {
    private static final Map<GameType, Supplier<Lobby<?, ?>>> constructors = new HashMap<>();
    static {
        constructors.put(GameTypes.BEDWARS, BedwarsLobby::new);
    }

    public static Lobby<?, ?> createLobby(GameType type) {
        if (type == null) return new MainLobby();

        Supplier<Lobby<?, ?>> sup = constructors.get(type);
        if (sup != null) return sup.get();

        return null;
    }
}
