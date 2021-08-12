package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.party.InstancePartyManager;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.gamemanager.teams.TeamPlayer;
import net.hypixel.network.api.priv.party.Party;

import java.util.*;

@Getter
@Setter
public abstract class TeamGame<P extends TeamPlayer<? extends TeamGame<P, T, M, MM>>, T extends Team<P, ? extends TeamGame<P, T, M, MM>>,
        M extends MapData, MM extends MapManager<M>> extends Game<P, M, MM> {
    private TeamManager<?, T> teamManager;

    public void teamBalance(Collection<P> players) {
        Set<P> playerSet = new HashSet<>(players);

        InstancePartyManager partyManager = getPartyManager();
        for (P player : players) {
            Party party = partyManager.byPlayer(player.getId());
            T team = getTeamManager().getSmallestTeam();
            if (party == null) {
                team.addPlayer(player);
                playerSet.remove(player);
            } else {
                party.getPlayers().forEach((id) -> {
                    if (team.getMaxSize() - team.getSize() > 0) {
                        P pl = getPlayerManager().getPlayer(id);
                        if (playerSet.contains(pl)) { //Only add if they haven't been added yet
                            team.addPlayer(pl);
                            playerSet.remove(pl);
                        }
                    }
                });
            }
        }
    }
}
