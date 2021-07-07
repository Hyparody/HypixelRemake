package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.gamemanager.teams.TeamPlayer;

@Getter
@Setter
public abstract class TeamGame<P extends TeamPlayer<? extends TeamGame<P, T, M>>, T extends Team<P, ? extends TeamGame<P, T, M>>, M extends MapData> extends Game<P, M> {
    private TeamManager<?, T> teamManager;
}
