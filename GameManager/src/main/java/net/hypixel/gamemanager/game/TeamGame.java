package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.gamemanager.teams.TeamPlayer;

@Getter
@Setter
public abstract class TeamGame<T extends TeamPlayer> extends Game<T> {
    private TeamManager<?> teamManager;
}
