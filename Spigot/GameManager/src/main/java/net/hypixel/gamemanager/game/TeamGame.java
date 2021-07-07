package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.teams.Team;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.gamemanager.teams.TeamPlayer;

@Getter
@Setter
public abstract class TeamGame<P extends TeamPlayer<? extends TeamGame<P, T, M, MM>>, T extends Team<P, ? extends TeamGame<P, T, M, MM>>,
        M extends MapData, MM extends MapManager<M>> extends Game<P, M, MM> {
    private TeamManager<?, T> teamManager;
}
