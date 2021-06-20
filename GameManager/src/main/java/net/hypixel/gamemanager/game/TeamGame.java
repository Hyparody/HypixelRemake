package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.gamemanager.teams.TeamPlayer;

@Getter
@Setter
public abstract class TeamGame<T extends TeamPlayer, M extends MapData> extends Game<T, M> {
    private TeamManager<?, ?> teamManager;
}
