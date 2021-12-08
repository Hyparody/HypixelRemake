package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.gamemanager.teams.TeamPlayer;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.game.GameState;
import net.ultragrav.chat.components.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public abstract class TeamGame<P extends TeamPlayer<? extends TeamGame<P, T, M, MM>>, T extends Team<P, ? extends TeamGame<P, T, M, MM>>,
        M extends MapData, MM extends MapManager<M>> extends Game<P, M, MM> {
    private TeamManager<?, T> teamManager;

    public void teamBalance(Collection<P> players) {
        Set<P> playerSet = new HashSet<>(players);

        for (P player : players) {
            Party party = this.partyManager.byPlayer(player.getId());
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

    @Override
    public void joinGame(P player) {
        player.rejoin();
    }

    @Override
    public void doChat(P player, String chat) {
        if (getGameState() != GameState.GAME) {
            super.doChat(player, chat);
            return;
        }

        // Team chat
        Component comp = formatChat(player, chat);
        Team<?, ?> team = player.getTeam();
        team.getPlayers().forEach(pl -> pl.sendMessage(comp));
    }

    @Override
    public String getChatDisplayName(P player) {
        if (getGameState() != GameState.GAME)
            return super.getChatDisplayName(player);
        TeamColor col = player.getTeam().getTeamColor();
        return col.getChatColor() + "[" + col.getName() + "] " + super.getChatDisplayName(player);
    }
}
