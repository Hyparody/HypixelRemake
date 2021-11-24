package net.hypixel.gamemanager.scoreboard;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.GamePlayer;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.List;

@Getter
@EqualsAndHashCode
public class SBPlayer<T extends GamePlayer> {
    private final List<SBoard<T>> boards = new ArrayList<>();
    private final T player;
    @Setter
    private Scoreboard currentScoreboardObject;
    private final String name;

    public SBPlayer(T player) {
        this.player = player;
        this.name = player.getName();
    }

    public SBoard<T> getCurrentBoard() {
        if(boards.isEmpty())
            return null;
        return boards.get(boards.size()-1);
    }

    public void addBoard(SBoard<T> board) {
        if (!containsBoard(board))
            boards.add(board);
    }

    public void removeBoard(SBoard<T> board) {
        boards.remove(board);
    }

    public boolean containsBoard(SBoard<T> board) {
        return boards.contains(board);
    }
}
