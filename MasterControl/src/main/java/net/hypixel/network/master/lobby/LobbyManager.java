package net.hypixel.network.master.lobby;

import lombok.RequiredArgsConstructor;
import net.hypixel.network.base.game.GameType;
import net.hypixel.util.lists.NonCollapsingList;

import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
public class LobbyManager {
    private final GameType gameType;

    private NonCollapsingList<Lobby> managedLobbies = new NonCollapsingList<>();

    public int addLobby(Lobby lobby) {
        return managedLobbies.addElement(lobby);
    }

    public void removeLobby(Lobby lobby) {
        managedLobbies.remove(lobby);
    }

    public List<Lobby> getLobbies() {
        return Collections.unmodifiableList(managedLobbies);
    }
}
